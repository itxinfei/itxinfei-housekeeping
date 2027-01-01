package com.itxinfei.housekeeping.orders.dispatch.service.impl;

import co.elastic.clients.elasticsearch._types.*;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.itxinfei.housekeeping.api.foundations.RegionApi;
import com.itxinfei.housekeeping.api.foundations.SysConfigApi;
import com.itxinfei.housekeeping.api.foundations.dto.response.ConfigRegionInnerResDTO;
import com.itxinfei.housekeeping.api.orders.OrdersSeizeApi;
import com.itxinfei.housekeeping.api.orders.dto.request.OrderSeizeReqDTO;
import com.itxinfei.housekeeping.common.constants.UserType;
import com.itxinfei.housekeeping.common.utils.*;
import com.itxinfei.housekeeping.common.utils.CollUtils;
import com.itxinfei.housekeeping.es.core.ElasticSearchTemplate;
import com.itxinfei.housekeeping.es.utils.SearchResponseUtils;
import com.itxinfei.housekeeping.orders.base.constants.RedisConstants;
import com.itxinfei.housekeeping.orders.base.mapper.OrdersDispatchMapper;
import com.itxinfei.housekeeping.orders.base.model.domain.OrdersDispatch;
import com.itxinfei.housekeeping.orders.base.model.domain.ServeProviderInfo;
import com.itxinfei.housekeeping.orders.base.utils.RedisUtils;
import com.itxinfei.housekeeping.orders.base.utils.ServeTimeUtils;
import com.itxinfei.housekeeping.orders.dispatch.enums.DispatchStrategyEnum;
import com.itxinfei.housekeeping.orders.dispatch.model.dto.ServeProviderDTO;
import com.itxinfei.housekeeping.orders.dispatch.service.IOrdersDispatchService;
import com.itxinfei.housekeeping.orders.dispatch.strategys.IDispatchStrategy;
import com.itxinfei.housekeeping.orders.dispatch.strategys.IDispatchStrategyManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import co.elastic.clients.elasticsearch._types.FieldValue;
import static com.itxinfei.housekeeping.orders.base.constants.EsIndexConstants.SERVER_PROVIDER_INFO;
import static com.itxinfei.housekeeping.orders.base.constants.RedisConstants.RedisKey.DISPATCH_LIST;

/**
 * <p>
 * 派单池 服务实现类
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2023-08-02
 */
@Service
@Slf4j
public class OrdersDispatchServiceImpl extends ServiceImpl<OrdersDispatchMapper, OrdersDispatch> implements IOrdersDispatchService {

    @Resource
    private RegionApi regionApi;

    @Resource
    private SysConfigApi sysConfigApi;

    @Resource
    private RedisTemplate redisTemplate;

    @Resource
    private IOrdersDispatchService ordersDispatchService;


    @Resource
    private IDispatchStrategyManager dispatchStrategyManager;

    @Resource
    private OrdersSeizeApi ordersSeizeApi;

    @Resource
    private com.itxinfei.housekeeping.statemachine.snapshot.BizSnapshotService bizSnapshotService;

    /**
     * 区域调度配置：优先读支付时快照（GAP-DISP-001，决策 3），无快照回退实时读配置
     */
    private ConfigRegionInnerResDTO loadRegionConfigSnapshot(Long orderId, String cityCode) {
        try {
            String bizData = bizSnapshotService.findLastSnapshotByBizIdAndState(
                    "orders_region_config", String.valueOf(orderId), null);
            if (bizData != null) {
                com.itxinfei.housekeeping.orders.base.model.dto.RegionConfigSnapshotDTO snapshot =
                        JsonUtils.toBean(bizData, com.itxinfei.housekeeping.orders.base.model.dto.RegionConfigSnapshotDTO.class);
                if (snapshot != null) {
                    ConfigRegionInnerResDTO config = new ConfigRegionInnerResDTO();
                    config.setCityCode(snapshot.getCityCode());
                    config.setStaffReceiveOrderMax(snapshot.getStaffReceiveOrderMax());
                    config.setInstitutionReceiveOrderMax(snapshot.getInstitutionReceiveOrderMax());
                    config.setStaffServeRadius(snapshot.getStaffServeRadius());
                    config.setInstitutionServeRadius(snapshot.getInstitutionServeRadius());
                    config.setDiversionInterval(snapshot.getDiversionInterval());
                    config.setSeizeTimeoutInterval(snapshot.getSeizeTimeoutInterval());
                    config.setDispatchStrategy(snapshot.getDispatchStrategy());
                    config.setDispatchPerRoundInterval(snapshot.getDispatchRoundIntervalSeconds());
                    return config;
                }
            }
        } catch (Exception e) {
            log.warn("订单 {} 读取配置快照失败，回退实时读配置", orderId, e);
        }
        return regionApi.findConfigRegionByCityCode(cityCode);
    }


    public void dispatch(Long id) {
        // 1.数据准备
        // 1.1.获取订单信息
        OrdersDispatch ordersDispatch = ordersDispatchService.getById(id);
        if (ordersDispatch == null) {
            // 订单不在直接删除
            redisTemplate.opsForZSet().remove(DISPATCH_LIST, id);
            return;
        }

        // 1.3.服务时间,格式yyyyMMddHH
        int serveTime = ServeTimeUtils.getServeTimeInt(ordersDispatch.getServeStartTime());
        // 1.4.区域调度配置：优先读支付时快照（GAP-DISP-001），无快照回退实时读配置
        ConfigRegionInnerResDTO configRegionInnerResDTO = loadRegionConfigSnapshot(id, ordersDispatch.getCityCode());
        // 1.5.获取派单规则
        DispatchStrategyEnum dispatchStrategyEnum = DispatchStrategyEnum.of(configRegionInnerResDTO.getDispatchStrategy());


        // 2.修改下次执行时间（派单轮间隔：快照优先，无快照读参数中心，单位秒，GAP-FD-003 统一单位），防止重复执行
        String cityCode = ordersDispatch.getCityCode();
        int roundIntervalSeconds = configRegionInnerResDTO.getDispatchPerRoundInterval() != null
                ? configRegionInnerResDTO.getDispatchPerRoundInterval()
                : getIntConfig("dispatch.roundIntervalSeconds", cityCode, 180);
        redisTemplate.opsForZSet().incrementScore(DISPATCH_LIST, id, roundIntervalSeconds);
        // 自动派单总开关：关闭后本轮不派单（读参数中心）
        boolean autoEnabled = getBoolConfig("dispatch.autoEnabled", cityCode, true);
        if (!autoEnabled) {
            log.info("id:{} 自动派单开关已关闭，跳过本轮派单", id);
            return;
        }
        // 2.获取派单人员或机构
        // 2.1.候选数、每轮派发人数读参数中心（GAP-DISP-005）；个人/机构半径取区域配置（GAP-DISP-002）
        int candidateSize = getIntConfig("dispatch.candidateSize", cityCode, 30);
        int perRoundCount = getIntConfig("dispatch.perRoundCount", cityCode, 1);
        // 排除本轮已派过的服务者/机构（GAP-DISP-003）
        Set<Long> triedProviderIds = getTriedProviderIds(id, cityCode);
        List<ServeProviderDTO> serveProvidersOfServe = searchDispatchInfo(cityCode,
                ordersDispatch.getServeItemId(),
                serveTime,
                dispatchStrategyEnum,
                ordersDispatch.getLon(),
                ordersDispatch.getLat(),
                perRoundCount,
                triedProviderIds,
                configRegionInnerResDTO);
        // 2.3.机构和服务人员列表合并，如果为空当前派单失败
        log.info("派单筛选前数据,id:{},{}",id, serveProvidersOfServe);
        if (CollUtils.isEmpty(serveProvidersOfServe)) {
            log.info("id:{}匹配不到人",id);
            // 候选为空：按轮累计失败次数，达阈值转人工（GAP-DISP-004）
            onDispatchRoundFail(id, cityCode, null);
            return;
        }

        // 3.派单过规则策略
        // 3.1.获取派单策略
        IDispatchStrategy dispatchStrategy = dispatchStrategyManager.get(dispatchStrategyEnum);
        // 3.2.过派单策略，并返回一个派单服务人员或机构
        ServeProviderDTO serveProvider = dispatchStrategy.getPrecedenceServeProvider(serveProvidersOfServe);
        log.info("id:{},serveProvider : {}",id, JsonUtils.toJsonStr(serveProvider));

//        // 4.机器抢单（机器派单开关读参数中心）
        boolean machineEnabled = getBoolConfig("seize.machineEnabled", cityCode, true);
        if (!machineEnabled) {
            log.info("id:{} 机器派单开关已关闭，跳过机器抢单", id);
            return;
        }
        OrderSeizeReqDTO orderSeizeReqDTO = new OrderSeizeReqDTO();
        orderSeizeReqDTO.setSeizeId(id);
        orderSeizeReqDTO.setServeProviderId(serveProvider.getId());
        orderSeizeReqDTO.setServeProviderType(serveProvider.getServeProviderType());
        try {
            ordersSeizeApi.machineSeize(orderSeizeReqDTO);
            // 抢单成功：清理失败计数与已派名单
            clearDispatchFailState(id, cityCode);
        } catch (Exception e) {
            log.warn("id:{} 本轮机器派单失败，候选服务者={}, 原因={}", id, serveProvider.getId(), e.getMessage());
            onDispatchRoundFail(id, cityCode, serveProvider);
        }
    }

    /**
     * 读取某订单本轮已尝试过的服务者/机构名单（GAP-DISP-003）
     */
    @SuppressWarnings("unchecked")
    private Set<Long> getTriedProviderIds(Long dispatchId, String cityCode) {
        String triedKey = triedProvidersKey(dispatchId, cityCode);
        Set<Object> members = redisTemplate.opsForSet().members(triedKey);
        if (CollUtils.isEmpty(members)) {
            return java.util.Collections.emptySet();
        }
        return members.stream()
                .map(Object::toString)
                .map(s -> {
                    try {
                        return Long.valueOf(s);
                    } catch (NumberFormatException ex) {
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }

    /**
     * 记录本轮已派过的候选；并累计连续失败次数，达阈值转人工（GAP-DISP-003/GAP-DISP-004）
     *
     * @param failedProvider 本轮失败的候选；候选为空时传 null（不计入已派名单）
     */
    private void onDispatchRoundFail(Long dispatchId, String cityCode, ServeProviderDTO failedProvider) {
        // 1.候选写入已派名单，下一轮检索排除
        if (failedProvider != null && failedProvider.getId() != null) {
            String triedKey = triedProvidersKey(dispatchId, cityCode);
            redisTemplate.opsForSet().add(triedKey, failedProvider.getId());
            redisTemplate.expire(triedKey, 1, TimeUnit.DAYS);
        }
        // 2.累计连续失败次数
        String failKey = failTimesKey(dispatchId, cityCode);
        Long failTimes = redisTemplate.opsForValue().increment(failKey);
        if (failTimes != null) {
            redisTemplate.expire(failKey, 1, TimeUnit.DAYS);
        }
        int threshold = getIntConfig("dispatch.failTransferManualThreshold", cityCode, 3);
        if (failTimes != null && failTimes >= threshold) {
            transferToManual(dispatchId, cityCode, failTimes.intValue());
        }
    }

    /**
     * 转人工：派单池标记 isTransferManual=1、移出派单 ZSet、清理本轮临时状态并记录告警日志
     */
    private void transferToManual(Long dispatchId, String cityCode, int failTimes) {
        try {
            lambdaUpdate()
                    .set(OrdersDispatch::getIsTransferManual, 1)
                    .eq(OrdersDispatch::getId, dispatchId)
                    .update();
            redisTemplate.opsForZSet().remove(DISPATCH_LIST, dispatchId);
            clearDispatchFailState(dispatchId, cityCode);
            // 告警：运营在异常订单池/人工指派入口跟进（GAP-DISP-004，独立异常池界面属 Sprint2）
            log.error("订单 {} 连续派单失败 {} 次，已转人工处理，cityCode={}", dispatchId, failTimes, cityCode);
        } catch (Exception e) {
            log.error("订单 {} 转人工失败", dispatchId, e);
        }
    }

    /**
     * 抢单成功后清理失败计数与已派名单
     */
    private void clearDispatchFailState(Long dispatchId, String cityCode) {
        redisTemplate.delete(failTimesKey(dispatchId, cityCode));
        redisTemplate.delete(triedProvidersKey(dispatchId, cityCode));
    }

    private String failTimesKey(Long dispatchId, String cityCode) {
        return String.format(RedisConstants.RedisKey.ORDERS_DISPATCH_FAILD_TIMES, dispatchId, RedisUtils.getCityIndex(cityCode));
    }

    private String triedProvidersKey(Long dispatchId, String cityCode) {
        return String.format(RedisConstants.RedisKey.ORDERS_DISPATCH_TRIED_PROVIDERS, dispatchId, RedisUtils.getCityIndex(cityCode));
    }

    private static final List<String> INCLUDE_FIELD_NAMES = Arrays.asList(
            LambdaUtils.getFieldName(ServeProviderInfo::getId), LambdaUtils.getUnderLineFieldName(ServeProviderInfo::getEvaluationScore),
            LambdaUtils.getUnderLineFieldName(ServeProviderInfo::getAcceptanceNum), LambdaUtils.getUnderLineFieldName(ServeProviderInfo::getServeProviderType));

    @Resource
    private ElasticSearchTemplate elasticSearchTemplate;

    /** 参数中心读取：未命中时用显式兜底值（禁止静默用 0） */
    private int getIntConfig(String key, String cityCode, int fallback) {
        try {
            String value = sysConfigApi.get(key, cityCode);
            return value == null ? fallback : Integer.parseInt(value.trim());
        } catch (Exception e) {
            log.warn("读取配置失败，使用兜底值：key={}, fallback={}", key, fallback, e);
            return fallback;
        }
    }

    private boolean getBoolConfig(String key, String cityCode, boolean fallback) {
        try {
            String value = sysConfigApi.get(key, cityCode);
            return value == null ? fallback : Boolean.parseBoolean(value.trim());
        } catch (Exception e) {
            log.warn("读取配置失败，使用兜底值：key={}, fallback={}", key, fallback, e);
            return fallback;
        }
    }

    @Override
    public List<ServeProviderDTO> searchDispatchInfo(String cityCode, long serveItemId, int serveTime, DispatchStrategyEnum dispatchStrategyEnum, Double lon, Double lat, int limit, Set<Long> excludeProviderIds, ConfigRegionInnerResDTO regionConfig) {
        // 个人/机构分别按区域配置半径检索（GAP-DISP-002）；区域配置缺失时回退参数中心兜底半径
        int fallbackRadius = getIntConfig("dispatch.radius.searchHardLimitKm", cityCode, 100);
        int staffRadius = regionConfig != null && regionConfig.getStaffServeRadius() != null ? regionConfig.getStaffServeRadius() : fallbackRadius;
        int institutionRadius = regionConfig != null && regionConfig.getInstitutionServeRadius() != null ? regionConfig.getInstitutionServeRadius() : fallbackRadius;

        List<ServeProviderDTO> staffList = queryProviderByType(cityCode, serveItemId, serveTime, dispatchStrategyEnum, lon, lat, excludeProviderIds, UserType.WORKER, staffRadius);
        List<ServeProviderDTO> institutionList = queryProviderByType(cityCode, serveItemId, serveTime, dispatchStrategyEnum, lon, lat, excludeProviderIds, UserType.INSTITUTION, institutionRadius);

        List<ServeProviderDTO> result = new ArrayList<>();
        if (CollUtils.isNotEmpty(staffList)) {
            result.addAll(staffList);
        }
        if (CollUtils.isNotEmpty(institutionList)) {
            result.addAll(institutionList);
        }
        // 双路合并后按策略排序：距离优先已在单次查询内排序，混合场景需重新按距离/评分归并
        result.sort(getComparator(dispatchStrategyEnum, lon, lat));
        // 按每轮派发人数截断（limit<=0 不截断，GAP-DISP-005）
        if (CollUtils.isNotEmpty(result) && limit > 0 && result.size() > limit) {
            result = new ArrayList<>(result.subList(0, limit));
        }
        return result;
    }

    /**
     * 按服务者类型与半径执行单次 ES 检索
     */
    private List<ServeProviderDTO> queryProviderByType(String cityCode, long serveItemId, int serveTime, DispatchStrategyEnum dispatchStrategyEnum, Double lon, Double lat, Set<Long> excludeProviderIds, int providerType, int radiusKm) {
        SearchRequest.Builder builder = new SearchRequest.Builder();
        // 1.匹配
        builder.query(qb ->
                qb.bool(b -> {
                    // 服务人员是否有服务时间冲突
                    b.mustNot(mn -> mn.term(t -> t.field(LambdaUtils.getUnderLineFieldName(ServeProviderInfo::getServeTimes)).value(serveTime)));
                    // 服务者类型：2 服务人员 / 3 机构
                    b.must(m -> m.term(t -> t.field(LambdaUtils.getUnderLineFieldName(ServeProviderInfo::getServeProviderType)).value(providerType)));
                    // 排除本轮已派过的服务者/机构（GAP-DISP-003）
                    if (CollUtils.isNotEmpty(excludeProviderIds)) {
                        List<FieldValue> excludeValues = excludeProviderIds.stream()
                                .map(id -> FieldValue.of(String.valueOf(id)))
                                .collect(Collectors.toList());
                        b.mustNot(mn -> mn.terms(t -> t.field(LambdaUtils.getUnderLineFieldName(ServeProviderInfo::getId)).terms(tt -> tt.value(excludeValues))));
                    }
                    // 开启接单
                    b.must(m -> m.term(t -> t.field(LambdaUtils.getUnderLineFieldName(ServeProviderInfo::getPickUp)).value(1)));
                    // 完成认证
                    b.must(m -> m.term(t -> t.field(LambdaUtils.getUnderLineFieldName(ServeProviderInfo::getSettingStatus)).value(1)));
                    // 当前所在城市
                    b.must(m -> m.term(t -> t.field(LambdaUtils.getUnderLineFieldName(ServeProviderInfo::getCityCode)).value(cityCode)));
                    // 服务项匹配
                    b.must(m -> m.term(t -> t.field(LambdaUtils.getUnderLineFieldName(ServeProviderInfo::getServeItemIds)).value(serveItemId)));
                    // 状态正常，0：正常，1：禁用
                    b.must(m -> m.term(t -> t.field(LambdaUtils.getUnderLineFieldName(ServeProviderInfo::getStatus)).value(0)));
                    // 距离限制（按类型对应半径）
                    b.must(m -> m.geoDistance(geoDistance -> {
                        geoDistance.distance(radiusKm + "km");
                        geoDistance.field(LambdaUtils.getFieldName(ServeProviderInfo::getLocation));
                        geoDistance.location(location ->
                                location.latlon(latlon -> latlon.lon(lon).lat(lat)));
                        return geoDistance;
                    }));

                    return b;
                }));
        // 2.排序
        builder.sort(getSortOptions(dispatchStrategyEnum, lon, lat));

        // 3.目标字段
        builder.source(s -> s.filter(ss -> ss.includes(INCLUDE_FIELD_NAMES)));
        // 4.候选池数量读参数中心 dispatch.candidateSize（GAP-CFG-001）
        builder.size(getIntConfig("dispatch.candidateSize", cityCode, 30));

        builder.index(SERVER_PROVIDER_INFO);

        // 5.查询数据
        SearchResponse<ServeProviderDTO> searchResponse = elasticSearchTemplate.opsForDoc().search(builder.build(), ServeProviderDTO.class);
        if (SearchResponseUtils.isNotSuccess(searchResponse)) {
            return java.util.Collections.emptyList();
        }
        // 6.结果映射：距离优先回填接单距离，接单数为空兜底 0
        if (DispatchStrategyEnum.DISTANCE.equals(dispatchStrategyEnum)) {
            return SearchResponseUtils.getResponse(searchResponse, (hit, source) -> {
                source.setAcceptanceDistance((int) hit.sort().get(0).doubleValue());
                source.setAcceptanceNum(ObjectUtils.isNull(source.getAcceptanceNum()) ? 0 : source.getAcceptanceNum());
            });
        }
        return SearchResponseUtils.getResponse(searchResponse);
    }


    /**
     * 排序策略
     *
     * @param dispatchStrategyEnum
     * @return
     */
    private List<SortOptions> getSortOptions(DispatchStrategyEnum dispatchStrategyEnum, Double lon, Double lat) {

        List<SortOptions> sortOptions = new ArrayList<>();
        switch (dispatchStrategyEnum) {
            case DISTANCE:
                GeoLocation.Builder geoLocationBuilder = new GeoLocation.Builder();
                geoLocationBuilder.latlon(latlon -> latlon.lon(lon).lat(lat));
                sortOptions.add(SortOptions.of(fn -> fn.geoDistance(geoDistance -> {
                    geoDistance.field(LambdaUtils.getFieldName(ServeProviderInfo::getLocation));
                    geoDistance.location(CollUtils.singletonList(geoLocationBuilder.build()));
                    geoDistance.distanceType(GeoDistanceType.Arc);
                    geoDistance.unit(DistanceUnit.Kilometers);
                    geoDistance.order(SortOrder.Asc);
                    return geoDistance;
                })));
                break;
            case EVELUATION_SCORE:
                sortOptions.add(SortOptions.of(fn -> fn.field(field -> {
                    field.field(LambdaUtils.getUnderLineFieldName(ServeProviderInfo::getEvaluationScore));
                    // 不存在设置为最低优先级
                    field.missing(5);
                    field.order(SortOrder.Desc);
                    return field;
                })));
                break;
            case LEAST_ACCEPT_ORDER:
                sortOptions.add(SortOptions.of(fn -> fn.field(field -> {
                    field.field(LambdaUtils.getUnderLineFieldName(ServeProviderInfo::getAcceptanceNum));
                    field.order(SortOrder.Asc);
                    // 不存在接单量按0处理
                    field.missing(0);
                    return field;
                })));
        }
        return sortOptions;
    }

    /**
     * 双路合并后的内存归并排序：与 ES 排序策略保持一致（距离/评分/接单量）
     */
    private java.util.Comparator<ServeProviderDTO> getComparator(DispatchStrategyEnum strategy, Double lon, Double lat) {
        switch (strategy) {
            case EVELUATION_SCORE:
                return java.util.Comparator.comparing(ServeProviderDTO::getEvaluationScore,
                        java.util.Comparator.nullsLast(java.util.Comparator.reverseOrder()));
            case LEAST_ACCEPT_ORDER:
                return java.util.Comparator.comparing(ServeProviderDTO::getAcceptanceNum,
                        java.util.Comparator.nullsLast(java.util.Comparator.naturalOrder()));
            case DISTANCE:
            default:
                return java.util.Comparator.comparing(ServeProviderDTO::getAcceptanceDistance,
                        java.util.Comparator.nullsLast(java.util.Comparator.naturalOrder()));
        }
    }
}
