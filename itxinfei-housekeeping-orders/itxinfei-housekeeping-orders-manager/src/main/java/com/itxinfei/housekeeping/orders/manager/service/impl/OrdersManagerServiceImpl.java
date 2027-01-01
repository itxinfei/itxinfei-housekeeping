package com.itxinfei.housekeeping.orders.manager.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.db.DbRuntimeException;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.itxinfei.housekeeping.api.customer.AddressBookApi;
import com.itxinfei.housekeeping.api.customer.DashboardApi;
import com.itxinfei.housekeeping.api.customer.InstitutionStaffApi;
import com.itxinfei.housekeeping.api.customer.ServeProviderApi;
import com.itxinfei.housekeeping.api.customer.dto.response.DashboardPendingCountResDTO;
import com.itxinfei.housekeeping.api.customer.dto.response.AddressBookResDTO;
import com.itxinfei.housekeeping.api.customer.dto.response.InstitutionStaffResDTO;
import com.itxinfei.housekeeping.api.customer.dto.response.ServeProviderResDTO;
import com.itxinfei.housekeeping.api.foundations.ServeApi;
import com.itxinfei.housekeeping.api.foundations.dto.response.ServeAggregationResDTO;
import com.itxinfei.housekeeping.api.orders.OrdersSeizeApi;
import com.itxinfei.housekeeping.api.orders.dto.request.OrderSeizeReqDTO;
import com.itxinfei.housekeeping.api.orders.dto.response.OrderCouponShareResDTO;
import com.itxinfei.housekeeping.api.orders.dto.response.OrderResDTO;
import com.itxinfei.housekeeping.api.orders.dto.response.OrderSimpleResDTO;
import com.itxinfei.housekeeping.api.trade.NativePayApi;
import com.itxinfei.housekeeping.api.trade.TradingApi;
import com.itxinfei.housekeeping.api.trade.dto.request.NativePayReqDTO;
import com.itxinfei.housekeeping.api.trade.dto.response.NativePayResDTO;
import com.itxinfei.housekeeping.api.trade.dto.response.TradingResDTO;
import com.itxinfei.housekeeping.api.trade.enums.PayChannelEnum;
import com.itxinfei.housekeeping.api.trade.enums.TradingStateEnum;
import com.itxinfei.housekeeping.common.constants.UserType;
import com.itxinfei.housekeeping.common.enums.EnableStatusEnum;
import com.itxinfei.housekeeping.common.expcetions.BadRequestException;
import com.itxinfei.housekeeping.common.expcetions.CommonException;
import com.itxinfei.housekeeping.common.expcetions.DBException;
import com.itxinfei.housekeeping.common.expcetions.ForbiddenOperationException;
import com.itxinfei.housekeeping.common.model.PageResult;
import com.itxinfei.housekeeping.common.model.msg.TradeStatusMsg;
import com.itxinfei.housekeeping.common.utils.*;
import com.itxinfei.housekeeping.mvc.utils.UserContext;
import com.itxinfei.housekeeping.mysql.utils.PageUtils;
import com.itxinfei.housekeeping.orders.base.config.OrderStateMachine;
import com.itxinfei.housekeeping.orders.base.enums.EvaluationStatusEnum;
import com.itxinfei.housekeeping.orders.base.enums.OrderPayStatusEnum;
import com.itxinfei.housekeeping.orders.base.enums.OrderRefundStatusEnum;
import com.itxinfei.housekeeping.orders.base.enums.OrderStatusChangeEventEnum;
import com.itxinfei.housekeeping.orders.base.enums.OrderStatusEnum;
import com.itxinfei.housekeeping.orders.base.enums.ServeStatusEnum;
import com.itxinfei.housekeeping.orders.base.mapper.OrdersDispatchMapper;
import com.itxinfei.housekeeping.orders.base.mapper.OrdersMapper;
import com.itxinfei.housekeeping.orders.base.model.domain.Orders;
import com.itxinfei.housekeeping.orders.base.model.domain.OrdersDispatch;
import com.itxinfei.housekeeping.orders.base.model.domain.OrdersServe;
import com.itxinfei.housekeeping.orders.base.model.dto.OrderSnapshotDTO;
import com.itxinfei.housekeeping.orders.base.service.IOrdersDiversionCommonService;
import com.itxinfei.housekeeping.orders.base.utils.RedisUtils;
import com.itxinfei.housekeeping.statemachine.snapshot.BizSnapshotService;
import com.itxinfei.housekeeping.orders.manager.model.dto.OrderCancelDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.request.OrderAssignReqDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.request.OrderPageQueryReqDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.request.OrdersPayReqDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.request.PlaceOrderReqDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.request.ExceptionOrderPageReqDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.response.ExceptionOrderResDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.response.OperationDashboardSummaryResDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.response.OperationOrdersDetailResDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.response.OperationOverTimeCountResDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.response.OrdersPayResDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.response.PlaceOrderResDTO;
import com.itxinfei.housekeeping.orders.manager.porperties.TradeProperties;
import com.itxinfei.housekeeping.orders.manager.service.IOrdersCreateService;
import com.itxinfei.housekeeping.orders.manager.service.IOrdersManagerService;
import com.itxinfei.housekeeping.orders.manager.service.IOrdersServeManagerService;
import com.itxinfei.housekeeping.orders.manager.strategy.OrderCancelStrategyManager;
import com.itxinfei.housekeeping.redis.helper.CacheHelper;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.itxinfei.housekeeping.common.constants.ErrorInfo.Code.TRADE_FAILED;
import static com.itxinfei.housekeeping.orders.base.constants.FieldConstants.SORT_BY;
import static com.itxinfei.housekeeping.orders.base.constants.RedisConstants.Lock.ORDERS_SHARD_KEY_ID_GENERATOR;
import static com.itxinfei.housekeeping.orders.base.constants.RedisConstants.RedisKey.DISPATCH_LIST;
import static com.itxinfei.housekeeping.orders.base.constants.RedisConstants.RedisKey.ORDERS;
import static com.itxinfei.housekeeping.orders.base.constants.RedisConstants.RedisKey.ORDERS_DISPATCH_FAILD_TIMES;
import static com.itxinfei.housekeeping.orders.base.constants.RedisConstants.RedisKey.ORDERS_DISPATCH_TRIED_PROVIDERS;
import static com.itxinfei.housekeeping.orders.base.constants.RedisConstants.Ttl.ORDERS_PAGE_TTL;

/**
 * <p>
 * 订单表 服务实现类
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2023-07-10
 */
@Slf4j
@Service
public class OrdersManagerServiceImpl extends ServiceImpl<OrdersMapper, Orders> implements IOrdersManagerService {

    /** 订单状态机名称（与 OrderStateMachine.getName() 一致，快照表 state_machine_name） */
    private static final String ORDER_STATE_MACHINE = "order";

    @Resource
    private IOrdersServeManagerService ordersServeManagerService;

    @Resource
    private ServeApi serveApi;

    @Resource
    private TradingApi tradingApi;

    @Resource
    private AddressBookApi addressBookApi;

    @Resource
    private IOrdersCreateService ordersCreateService;

    @Resource
    private RedisTemplate<String, Long> redisTemplate;


    @Resource
    private ServeProviderApi serveProviderApi;
    @Resource
    private InstitutionStaffApi institutionStaffApi;
    @Resource
    private OrderCancelStrategyManager orderCancelStrategyManager;

    @Resource
    private IOrdersDiversionCommonService ordersDiversionService;
    @Resource
    private OrderStateMachine orderStateMachine;
    @Resource
    private TradeProperties tradeProperties;
    @Resource
    private NativePayApi nativePayApi;
    @Resource
    private CacheHelper cacheHelper;
    @Resource
    private OrdersManagerServiceImpl owner;
    @Resource
    private com.itxinfei.housekeeping.orders.base.config.OrdersBaseConfigReader configReader;
    @Resource
    private OrdersDispatchMapper ordersDispatchMapper;
    @Resource
    private OrdersSeizeApi ordersSeizeApi;
    @Resource
    private DashboardApi dashboardApi;
    @Resource
    private BizSnapshotService bizSnapshotService;


    @Override
    public List<Orders> batchQuery(List<Long> ids) {
        LambdaQueryWrapper<Orders> queryWrapper = Wrappers.<Orders>lambdaQuery().in(Orders::getId, ids).ge(Orders::getUserId, 0);
        return baseMapper.selectList(queryWrapper);
    }

    /**
     * 批量读取支付段券分摊快照（20-Sprint4 §4.3）。
     *
     * <p>读状态机快照中支付事件（PAYED，目标状态 DISPATCHING）写入的 JSON，
     * 反序列化取 couponPaid/couponIssuer/couponShareRate；未命中返回三字段 null（结算侧兑底并告警）。
     * 分片说明：biz_snapshot 按 biz_id 路由表、db_shard_id 路由库，本查询仅带 bizId，
     * ShardingSphere 会向三个分库广播（性能可接受，仅在结算 Job 调用）。</p>
     */
    @Override
    public List<OrderCouponShareResDTO> queryCouponShare(List<Long> orderIds) {
        List<OrderCouponShareResDTO> result = new java.util.ArrayList<>();
        if (ObjectUtil.isEmpty(orderIds)) {
            return result;
        }
        for (Long orderId : orderIds) {
            OrderCouponShareResDTO dto = new OrderCouponShareResDTO();
            dto.setOrderId(orderId);
            try {
                String json = bizSnapshotService.findLastSnapshotByBizIdAndState(
                        ORDER_STATE_MACHINE, String.valueOf(orderId), OrderStatusEnum.DISPATCHING.getCode());
                if (ObjectUtil.isNotEmpty(json)) {
                    OrderSnapshotDTO snapshot = JSONUtil.toBean(json, OrderSnapshotDTO.class);
                    if (snapshot != null) {
                        dto.setCouponPaid(snapshot.getCouponPaid());
                        dto.setCouponIssuer(snapshot.getCouponIssuer());
                        dto.setCouponShareRate(snapshot.getCouponShareRate());
                    }
                }
            } catch (Exception e) {
                log.error("[券分摊] 读取订单快照失败 orderId={}", orderId, e);
            }
            result.add(dto);
        }
        return result;
    }

    @Override
    public Integer countInProgressByUserId(Long userId) {
        // 进行中状态：待支付、派单中、待服务、服务中（CU-AUTH-002 注销前置校验）
        LambdaQueryWrapper<Orders> queryWrapper = Wrappers.<Orders>lambdaQuery()
                .eq(Orders::getUserId, userId)
                .in(Orders::getOrdersStatus, CollUtils.newArrayList(
                        OrderStatusEnum.NO_PAY.getStatus(),
                        OrderStatusEnum.DISPATCHING.getStatus(),
                        OrderStatusEnum.NO_SERVE.getStatus(),
                        OrderStatusEnum.SERVING.getStatus()));
        return Math.toIntExact(baseMapper.selectCount(queryWrapper));
    }

    /**
     * 服务超时宽限（分钟）：实际开始晚于预约该值记服务超时，仅作看板提醒，不自动取消/记违约。
     */
    private static final long SERVE_OVERTIME_GRACE_MINUTES = 30L;

    /**
     * 待接单临近阈值（小时）：派单中且距预约不足该值计入待接单。
     */
    private static final long ACCEPT_PENDING_HOURS = 2L;

    @Override
    public OperationOverTimeCountResDTO countOverTime() {
        LocalDateTime now = LocalDateTime.now();
        // 派单超时：派单中且已过预约时间
        Long dispatchOverTime = baseMapper.selectCount(Wrappers.<Orders>lambdaQuery()
                .eq(Orders::getOrdersStatus, OrderStatusEnum.DISPATCHING.getStatus())
                .lt(Orders::getServeStartTime, now));
        // 服务超时：待服务/服务中，已实际上门，且实际开始晚于预约 30 分钟
        Long serveOverTime = ordersServeManagerService.lambdaQuery()
                .in(OrdersServe::getServeStatus,
                        ServeStatusEnum.NO_SERVED.getStatus(), ServeStatusEnum.SERVING.getStatus())
                .isNotNull(OrdersServe::getRealServeStartTime)
                .apply("real_serve_start_time > DATE_ADD(serve_start_time, INTERVAL {0} MINUTE)",
                        SERVE_OVERTIME_GRACE_MINUTES)
                .count();
        long dispatch = dispatchOverTime == null ? 0L : dispatchOverTime;
        long serve = serveOverTime == null ? 0L : serveOverTime;
        return new OperationOverTimeCountResDTO(dispatch, serve, dispatch + serve);
    }

    @Override
    public OperationDashboardSummaryResDTO dashboardSummary() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();

        // 今日订单量：今日 00:00 起创建（含取消）
        Long todayOrderCount = baseMapper.selectCount(
                Wrappers.<Orders>lambdaQuery().ge(Orders::getCreateTime, todayStart));

        // 今日成交额：今日支付成功订单实付合计
        List<Orders> paidOrders = baseMapper.selectList(Wrappers.<Orders>lambdaQuery()
                .isNotNull(Orders::getPayTime).ge(Orders::getPayTime, todayStart)
                .select(Orders::getRealPayAmount));
        BigDecimal todayGmv = paidOrders.stream()
                .map(Orders::getRealPayAmount).filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 待接单：派单中且距预约不足 2 小时
        Long pendingAcceptCount = baseMapper.selectCount(Wrappers.<Orders>lambdaQuery()
                .eq(Orders::getOrdersStatus, OrderStatusEnum.DISPATCHING.getStatus())
                .le(Orders::getServeStartTime, now.plusHours(ACCEPT_PENDING_HOURS)));

        // 退款失败
        Long refundFailCount = baseMapper.selectCount(Wrappers.<Orders>lambdaQuery()
                .eq(Orders::getRefundStatus, OrderRefundStatusEnum.REFUND_FAIL.getStatus()));

        // 活跃服务者：今日有接单（服务单创建）或完成（实际完成）行为，按服务者去重
        List<OrdersServe> activeServes = ordersServeManagerService.lambdaQuery()
                .and(w -> w.ge(OrdersServe::getCreateTime, todayStart)
                        .or().ge(OrdersServe::getRealServeEndTime, todayStart))
                .select(OrdersServe::getServeProviderId)
                .list();
        long activeProviderCount = activeServes.stream()
                .map(OrdersServe::getServeProviderId).filter(Objects::nonNull).distinct().count();

        // 跨域指标：customer 待审核认证 + 差评待处理；远程失败兜底 0，不阻断看板
        long pendingCertCount = 0L;
        long badReviewPendingCount = 0L;
        try {
            DashboardPendingCountResDTO pending = dashboardApi.pendingCounts();
            if (pending != null) {
                pendingCertCount = pending.getPendingCertCount() == null ? 0L : pending.getPendingCertCount();
                badReviewPendingCount = pending.getBadReviewPendingCount() == null ? 0L : pending.getBadReviewPendingCount();
            }
        } catch (Exception e) {
            log.warn("看板 customer 域待办计数获取失败，兜底为 0", e);
        }

        OperationDashboardSummaryResDTO dto = new OperationDashboardSummaryResDTO();
        dto.setTodayOrderCount(todayOrderCount == null ? 0L : todayOrderCount);
        dto.setTodayGmv(todayGmv);
        dto.setPendingAcceptCount(pendingAcceptCount == null ? 0L : pendingAcceptCount);
        dto.setOverTimeCount(countOverTime());
        dto.setPendingCertCount(pendingCertCount);
        dto.setRefundFailCount(refundFailCount == null ? 0L : refundFailCount);
        dto.setActiveProviderCount(activeProviderCount);
        dto.setBadReviewPendingCount(badReviewPendingCount);
        return dto;
    }

    @Override
    public Orders queryById(Long id) {
        return baseMapper.selectById(id);
//        List<Orders> list = lambdaQuery()
//                .eq(Orders::getId, id)
//                .ge(Orders::getUserId, 0)
//                .last("limit 1")
//                .list();
//        return CollUtils.getFirst(list);
    }


    /**
     * 用户端-订单显示状态设置
     *
     * @param id            订单id
     * @param displayStatus 用户端是否展示，1：展示，0：隐藏
     */
    @Override
    public void displaySetting(Long id, Integer displayStatus) {
        LambdaUpdateWrapper<Orders> updateWrapper = Wrappers.<Orders>lambdaUpdate().eq(Orders::getId, id).ge(Orders::getUserId, 0).set(Orders::getDisplay, displayStatus);
        super.update(updateWrapper);
    }

    /**
     * 管理端 - 分页查询订单id列表
     *
     * @param orderPageQueryReqDTO 分页查询模型
     * @return 分页结果
     */
    @Override
    public Page<Long> operationPageQueryOrdersIdList(OrderPageQueryReqDTO orderPageQueryReqDTO) {
        //1.构造查询条件
        Page<Orders> page = PageUtils.parsePageQuery(orderPageQueryReqDTO, Orders.class);
        LambdaQueryWrapper<Orders> queryWrapper = Wrappers.<Orders>lambdaQuery().eq(ObjectUtil.isNotEmpty(orderPageQueryReqDTO.getContactsPhone()), Orders::getContactsPhone, orderPageQueryReqDTO.getContactsPhone()).eq(ObjectUtil.isNotEmpty(orderPageQueryReqDTO.getOrdersStatus()), Orders::getOrdersStatus, orderPageQueryReqDTO.getOrdersStatus()).eq(ObjectUtil.isNotEmpty(orderPageQueryReqDTO.getPayStatus()), Orders::getPayStatus, orderPageQueryReqDTO.getPayStatus()).eq(ObjectUtil.isNotEmpty(orderPageQueryReqDTO.getRefundStatus()), Orders::getRefundStatus, orderPageQueryReqDTO.getRefundStatus()).between(ObjectUtil.isAllNotEmpty(orderPageQueryReqDTO.getMinCreateTime(), orderPageQueryReqDTO.getMaxCreateTime()), Orders::getCreateTime, orderPageQueryReqDTO.getMinCreateTime(), orderPageQueryReqDTO.getMaxCreateTime()).gt(Orders::getUserId, 0).select(Orders::getId);

        if (ObjectUtil.isNotEmpty(orderPageQueryReqDTO.getId())) {
            queryWrapper.eq(Orders::getId, orderPageQueryReqDTO.getId());
        } else {
            queryWrapper.gt(Orders::getId, 0);
        }

        //2.分页查询
        Page<Orders> ordersPage = baseMapper.selectPage(page, queryWrapper);

        //3.封装结果，查询数据为空，直接返回
        Page<Long> orderIdsPage = new Page<>();
        BeanUtil.copyProperties(ordersPage, orderIdsPage, "records");
        if (ObjectUtil.isEmpty(ordersPage.getRecords())) {
            return orderIdsPage;
        }

        //4.查询结果不为空，提取订单id封装
        List<Long> orderIdList = ordersPage.getRecords().stream().map(Orders::getId).collect(Collectors.toList());
        orderIdsPage.setRecords(orderIdList);
        return orderIdsPage;
    }

    /**
     * 根据订单id列表查询并排序
     *
     * @param orderPageQueryReqDTO 订单分页查询请求
     * @return 订单列表
     */
    @Override
    public List<Orders> queryAndSortOrdersListByIds(OrderPageQueryReqDTO orderPageQueryReqDTO) {
        //1.构造查询条件
        Page<Orders> page = new Page<>();
        page.setSize(orderPageQueryReqDTO.getPageSize());
        page.setOrders(PageUtils.getOrderItems(orderPageQueryReqDTO, Orders.class));
        LambdaQueryWrapper<Orders> queryWrapper = Wrappers.<Orders>lambdaQuery().in(Orders::getId, orderPageQueryReqDTO.getOrdersIdList()).eq(ObjectUtils.isNotNull(orderPageQueryReqDTO.getUserId()), Orders::getUserId, orderPageQueryReqDTO.getUserId()).gt(ObjectUtils.isNull(orderPageQueryReqDTO.getUserId()), Orders::getUserId, 0);

        //2.分页查询
        page.setSearchCount(false);
        Page<Orders> ordersPage = baseMapper.selectPage(page, queryWrapper);
        if (ObjectUtil.isEmpty(ordersPage.getRecords())) {
            return Collections.emptyList();
        }

        return ordersPage.getRecords();
    }


    /**
     * 查询超过评价时间的订单
     *
     * @param count 订单数量
     * @return 订单列表
     */
    @Override
    public List<Orders> queryOverTimeEvaluateOrdersList(Integer count) {
        // 自动好评窗口读参数中心 order.evaluation.autoGoodDays（日，兜底 15）；完成后超过该天数未评价的订单纳入自动好评
        int autoGoodDays = configReader.getInt("order.evaluation.autoGoodDays", null, 15);
        LambdaQueryWrapper<Orders> queryWrapper = Wrappers.<Orders>lambdaQuery().eq(Orders::getOrdersStatus, OrderStatusEnum.FINISHED.getStatus())
                .lt(Orders::getUpdateTime, LocalDateTime.now().minusDays(autoGoodDays)).gt(Orders::getId, 0).gt(Orders::getUserId, 0).orderByAsc(Orders::getUpdateTime);
        // 不用 last("LIMIT N")：与全局分页拦截器叠加成非法 SQL（见 05 清单 P1-3）；条数限制改由内存截断
        int maxRows = count == null ? 0 : Math.max(1, count);
        List<Orders> ordersList = baseMapper.selectList(queryWrapper).stream().limit(maxRows).toList();
        if (ObjectUtil.isEmpty(ordersList)) {
            return Collections.emptyList();
        }

        return ordersList;
    }

    /**
     * 根据订单id查询
     *
     * @param id 订单id
     * @return 订单详情
     */
    @Override
    public OrderResDTO getDetail(Long id) {
        //从快照中查询订单数据
        String jsonResult = orderStateMachine.getCurrentSnapshotCache(String.valueOf(id));
        OrderSnapshotDTO orderSnapshotDTO = JSONUtil.toBean(jsonResult, OrderSnapshotDTO.class);
        //二层鉴权：C 端只能查看本人订单（GAP-SEC-001，修复归属校验被注释导致的越权）
        Long currentUserId = UserContext.currentUserId();
        if (ObjectUtil.equal(UserType.C_USER, UserContext.currentUser().getUserType())
                && ObjectUtil.isNotNull(orderSnapshotDTO.getUserId())
                && ObjectUtil.notEqual(currentUserId, orderSnapshotDTO.getUserId())) {
            throw new ForbiddenOperationException("无权查看他人订单");
        }
        //如果未支付则判断是否超时并取消订单
        if (orderSnapshotDTO.getPayStatus() == OrderPayStatusEnum.NO_PAY.getStatus()) {
            orderSnapshotDTO = canalIfPayOvertime(orderSnapshotDTO);
        }
        //快照生成早于订单号字段时会缺失，回源主表补齐，保证列表与详情口径一致
        fillOrdersCodeIfAbsent(orderSnapshotDTO, id);
        OrderResDTO orderResDTO = BeanUtil.toBean(orderSnapshotDTO, OrderResDTO.class);

        //封装服务人员id、姓名、开始服务时间、结束服务时间
        OrdersServe ordersServe = ordersServeManagerService.queryById(id);
        if (ObjectUtil.isNotEmpty(ordersServe)) {
            orderResDTO.setServeActualStartTime(ordersServe.getRealServeStartTime());
            orderResDTO.setServeActualEndTime(ordersServe.getRealServeEndTime());

            ServeProviderResDTO serveProviderResDTO = serveProviderApi.getDetail(ordersServe.getServeProviderId());
            if (ObjectUtil.equal(UserType.WORKER, ordersServe.getServeProviderType())) {
                orderResDTO.setServerId(ordersServe.getServeProviderId());
                orderResDTO.setServerName(serveProviderResDTO.getName());
            } else if (ObjectUtil.isNotEmpty(ordersServe.getInstitutionStaffId())) {
                InstitutionStaffResDTO institutionStaffResDTO = institutionStaffApi.findByIdAndInstitutionId(ordersServe.getInstitutionStaffId(), serveProviderResDTO.getId());
                orderResDTO.setServerId(ordersServe.getInstitutionStaffId());
                orderResDTO.setServerName(institutionStaffResDTO.getName());
            }
        }

        return orderResDTO;
    }

    /**
     * 快照缺少订单号时回源主表补齐（订单号是后加字段，历史快照不会带）
     *
     * @param snapshot 快照对象
     * @param id       订单id
     */
    private void fillOrdersCodeIfAbsent(OrderSnapshotDTO snapshot, Long id) {
        if (snapshot == null || ObjectUtil.isNotEmpty(snapshot.getOrdersCode())) {
            return;
        }
        Orders orders = baseMapper.selectById(id);
        if (ObjectUtil.isNotNull(orders)) {
            snapshot.setOrdersCode(orders.getOrdersCode());
        }
    }

    /**
     * 如果支付过期则取消订单
     *
     * @param orderSnapshotDTO
     */
    private OrderSnapshotDTO canalIfPayOvertime(OrderSnapshotDTO orderSnapshotDTO) {
        //创建订单未支付15分钟后自动取消
        if (orderSnapshotDTO.getCreateTime().plusMinutes(15).isBefore(LocalDateTime.now())) {
            //只看库表当前状态：已取消/已支付的单不再重复走超时取消
            //（取消策略只注册了待支付等可取消状态，对终态取不到策略会抛「不被许可的操作」，
            //  而快照状态在极端时序下可能与库不一致，故以库为准）
            Orders currentOrders = baseMapper.selectById(orderSnapshotDTO.getId());
            if (ObjectUtil.isNotNull(currentOrders)
                    && ObjectUtil.notEqual(currentOrders.getOrdersStatus(), OrderStatusEnum.NO_PAY.getStatus())) {
                return orderSnapshotDTO;
            }
            //查询支付结果，如果支付最新状态仍是未支付进行取消订单
            int payResultFromTradServer = ordersCreateService.getPayResultFromTradServer(orderSnapshotDTO.getId());
            //trade 不可用时无法区分「未支付」与「回调丢失」，本次不自动取消，避免误杀已付订单
            if (ObjectUtil.equals(payResultFromTradServer, IOrdersCreateService.PAY_QUERY_FAILED)) {
                log.warn("订单 {} 支付结果查询失败（trade 不可用），本次跳过超时自动取消", orderSnapshotDTO.getId());
                return orderSnapshotDTO;
            }
            if (payResultFromTradServer != 4) {
                //取消订单
                OrderCancelDTO orderCancelDTO = BeanUtil.toBean(orderSnapshotDTO, OrderCancelDTO.class);
                orderCancelDTO.setCurrentUserType(UserType.SYSTEM);
                orderCancelDTO.setCancelReason("订单超时支付，自动取消");
                cancel(orderCancelDTO);
            }

            //从快照中查询订单数据
            String jsonResult = orderStateMachine.getCurrentSnapshotCache(String.valueOf(orderSnapshotDTO.getId()));
            orderSnapshotDTO = JSONUtil.toBean(jsonResult, OrderSnapshotDTO.class);
            return orderSnapshotDTO;
        }
        return orderSnapshotDTO;

    }


    /**
     * 订单信息聚合
     *
     * @param id 订单id
     * @return 订单详情
     */
    @Override
    public OperationOrdersDetailResDTO aggregation(Long id) {
        //1.订单信息
        String jsonResult = orderStateMachine.getCurrentSnapshotCache(String.valueOf(id));
        OrderSnapshotDTO orderSnapshotDTO = JSONUtil.toBean(jsonResult, OrderSnapshotDTO.class);
        //快照缺订单号时回源主表补齐（同 getDetail）
        fillOrdersCodeIfAbsent(orderSnapshotDTO, id);
        Orders orders = BeanUtil.toBean(orderSnapshotDTO, Orders.class);

        //订单信息
        OperationOrdersDetailResDTO.OrderInfo orderInfo = BeanUtil.toBean(orderSnapshotDTO, OperationOrdersDetailResDTO.OrderInfo.class);

        //支付信息
        OperationOrdersDetailResDTO.PayInfo payInfo = BeanUtil.toBean(orderSnapshotDTO, OperationOrdersDetailResDTO.PayInfo.class);

        //退款信息
        OperationOrdersDetailResDTO.RefundInfo refundInfo = BeanUtil.toBean(orderSnapshotDTO, OperationOrdersDetailResDTO.RefundInfo.class);

        //订单取消信息
        OperationOrdersDetailResDTO.CancelInfo cancelInfo = BeanUtil.toBean(orderSnapshotDTO, OperationOrdersDetailResDTO.CancelInfo.class);

        //3.服务单信息
        OperationOrdersDetailResDTO.ServeInfo serveInfo = new OperationOrdersDetailResDTO.ServeInfo();
        OrdersServe ordersServe = ordersServeManagerService.queryById(id);
        if (ObjectUtil.isNotEmpty(ordersServe)) {
            //用户类型，2：服务人员，3：机构
            Integer serveProviderType = ordersServe.getServeProviderType();

            //服务人员/机构名称
            ServeProviderResDTO serveProviderResDTO = serveProviderApi.getDetail(ordersServe.getServeProviderId());
            String serveProviderName = serveProviderResDTO.getName();

            //机构下属员工姓名
            String institutionStaffName = null;
            String institutionStaffPhone = null;
            if (ObjectUtil.equal(ordersServe.getServeProviderType(), UserType.INSTITUTION) && null != ordersServe.getInstitutionStaffId()) {
                InstitutionStaffResDTO institutionStaffResDTO = institutionStaffApi.findByIdAndInstitutionId(ordersServe.getInstitutionStaffId(), ordersServe.getServeProviderId());
                institutionStaffName = institutionStaffResDTO.getName();
                institutionStaffPhone = institutionStaffResDTO.getPhone();
            }

            //组装服务信息
            serveInfo.setServeProviderType(serveProviderType);
            serveInfo.setServeProviderName(serveProviderName);
            serveInfo.setInstitutionStaffName(institutionStaffName);

            serveInfo.setRealServeStartTime(ordersServe.getRealServeStartTime());
            serveInfo.setServeBeforeIllustrate(ordersServe.getServeBeforeIllustrate());
            serveInfo.setServeBeforeImgs(ordersServe.getServeBeforeImgs());

            serveInfo.setRealServeEndTime(ordersServe.getRealServeEndTime());
            serveInfo.setServeAfterIllustrate(ordersServe.getServeAfterIllustrate());
            serveInfo.setServeAfterImgs(ordersServe.getServeAfterImgs());

            //组装订单中的服务人员信息
            orderInfo.setServeProviderType(serveProviderType);
            orderInfo.setServeProviderName(serveProviderName);
            orderInfo.setServeProviderPhone(serveProviderResDTO.getPhone());
            orderInfo.setInstitutionStaffName(institutionStaffName);
            orderInfo.setInstitutionStaffPhone(institutionStaffPhone);
        }

        //4.处理订单进度条
        List<OperationOrdersDetailResDTO.OrderProgress> orderProgresses = orderProgressHandler(orders, ordersServe, orderSnapshotDTO.getCancelTime());

        OperationOrdersDetailResDTO operationOrdersDetailResDTO = new OperationOrdersDetailResDTO();
        operationOrdersDetailResDTO.setOrdersProgress(orderProgresses);
        operationOrdersDetailResDTO.setOrderInfo(orderInfo);
        operationOrdersDetailResDTO.setPayInfo(payInfo);
        operationOrdersDetailResDTO.setServeInfo(serveInfo);
        operationOrdersDetailResDTO.setRefundInfo(refundInfo);
        operationOrdersDetailResDTO.setCancelInfo(cancelInfo);
        return operationOrdersDetailResDTO;
    }


    /**
     * 计算订单进度条
     *
     * @param orders      订单
     * @param ordersServe 服务单
     * @return 订单进度条
     */
    private List<OperationOrdersDetailResDTO.OrderProgress> orderProgressHandler(Orders orders, OrdersServe ordersServe, LocalDateTime cancelTime) {
        List<OperationOrdersDetailResDTO.OrderProgress> orderProgressList = new ArrayList<>();
        LocalDateTime payTime = orders.getPayTime();

        //1.异常过程
        OperationOrdersDetailResDTO.OrderProgress exceptionProgress = null;
        boolean isException = OrderStatusEnum.CANCELED.getStatus().equals(orders.getOrdersStatus()) || OrderStatusEnum.CLOSED.getStatus().equals(orders.getOrdersStatus());
        if (isException) {
            //如果支付时间不为空，则为退款状态，否则为取消状态
            Integer exceptionStatus = ObjectUtil.isNotEmpty(payTime) ? OrderStatusEnum.CLOSED.getStatus() : OrderStatusEnum.CANCELED.getStatus();

            exceptionProgress = new OperationOrdersDetailResDTO.OrderProgress(exceptionStatus, cancelTime);
        }

        //2.支付过程
        //如果支付时间不为空，则为已支付（派单中）状态，否则为待支付状态
        Integer payStatus = ObjectUtil.isNotEmpty(payTime) ? OrderStatusEnum.DISPATCHING.getStatus() : OrderStatusEnum.NO_PAY.getStatus();
        LocalDateTime payDateTime = ObjectUtil.isNotEmpty(payTime) ? payTime : orders.getCreateTime();

        OperationOrdersDetailResDTO.OrderProgress payProgress = new OperationOrdersDetailResDTO.OrderProgress(payStatus, payDateTime);
        orderProgressList.add(payProgress);

        //2.1支付状态为空说明未到达派单过程，直接返回
        if (ObjectUtil.isEmpty(payTime)) {
            exceptionProgressJudge(orderProgressList, exceptionProgress);
            return orderProgressList;
        }

        //3.派单过程
        //如果存在服务单，则为派单成功（待服务）状态，否则为派单中状态
        Integer dispatchStatus = null != ordersServe ? OrderStatusEnum.NO_SERVE.getStatus() : OrderStatusEnum.DISPATCHING.getStatus();
        LocalDateTime dispatchDateTime = null != ordersServe ? ordersServe.getCreateTime() : payTime;

        OperationOrdersDetailResDTO.OrderProgress dispatchProgress = new OperationOrdersDetailResDTO.OrderProgress(dispatchStatus, dispatchDateTime);
        orderProgressList.add(dispatchProgress);

        //3.1实际开始服务时间为空说明未到达服务过程，直接返回
        if (null == ordersServe || ObjectUtil.isEmpty(ordersServe.getRealServeStartTime())) {
            exceptionProgressJudge(orderProgressList, exceptionProgress);
            return orderProgressList;
        }

        //4.服务过程
        //如果存在实际服务完成时间，则为订单完成状态，否则为开始服务（服务中）状态
        Integer serveStatus = ObjectUtil.isNotEmpty(ordersServe.getRealServeEndTime()) ? OrderStatusEnum.FINISHED.getStatus() : OrderStatusEnum.SERVING.getStatus();
        LocalDateTime serveDateTime = ObjectUtil.isNotEmpty(ordersServe.getRealServeEndTime()) ? ordersServe.getRealServeEndTime() : ordersServe.getRealServeStartTime();

        OperationOrdersDetailResDTO.OrderProgress serveProgress = new OperationOrdersDetailResDTO.OrderProgress(serveStatus, serveDateTime);
        orderProgressList.add(serveProgress);

        exceptionProgressJudge(orderProgressList, exceptionProgress);
        return orderProgressList;
    }

    /**
     * 异常过程处理
     *
     * @param orderProgressList 订单进度列表
     * @param exceptionProgress 异常过程
     */
    private void exceptionProgressJudge(List<OperationOrdersDetailResDTO.OrderProgress> orderProgressList, OperationOrdersDetailResDTO.OrderProgress exceptionProgress) {
        if (ObjectUtil.isNotEmpty(exceptionProgress)) {
            orderProgressList.add(exceptionProgress);
        }
    }

    /**
     * 取消订单：按「用户类型 + 订单状态」路由到对应取消策略（GAP-ORD-002 取消后池一致性）
     *
     * @param orderCancelDTO 取消订单模型
     */
    @Override
    public void cancel(OrderCancelDTO orderCancelDTO) {
        // 券回退由取消策略收口在 OrderCancelStrategyManager.cancel 内统一处理，此处不再重复调用
        orderCancelStrategyManager.cancel(orderCancelDTO);
    }


    /**
     * 用户端-订单删除（隐藏）
     *
     * @param id       订单id
     * @param userType 用户类型
     * @param userId   用户id
     */
    @Override
    @Transactional
    public void hide(Long id, Integer userType, Long userId) {
        //1.校验用户类型是否为普通用户
        if (ObjectUtil.notEqual(userType, UserType.C_USER)) {
            throw new ForbiddenOperationException("非普通用户不可操作");
        }

        //2.校验该操作是否为本人
        Orders orders = queryById(id);
        if (ObjectUtil.notEqual(userId, orders.getUserId())) {
            throw new ForbiddenOperationException("非本人不可操作");
        }

        //3.校验订单状态，只能取消状态、关闭状态才能删除
        if (ObjectUtil.notEqual(OrderStatusEnum.CANCELED.getStatus(), orders.getOrdersStatus()) && ObjectUtil.notEqual(OrderStatusEnum.CLOSED.getStatus(), orders.getOrdersStatus())) {
            throw new ForbiddenOperationException("订单非取消、关闭状态不可操作");
        }

        //4.更新订单显示状态为隐藏
        displaySetting(id, EnableStatusEnum.DISABLE.getStatus());
    }

    /**
     * 管理端 - 分页查询
     *
     * @param orderPageQueryReqDTO 分页查询条件
     * @return 分页结果
     */
    @Override
    public PageResult<OrderSimpleResDTO> operationPageQuery(OrderPageQueryReqDTO orderPageQueryReqDTO) {
        //1.分页查询订单id列表
        Page<Long> ordersIdPage = operationPageQueryOrdersIdList(orderPageQueryReqDTO);
        if (ObjectUtil.isEmpty(ordersIdPage.getRecords())) {
            return PageUtils.toPage(ordersIdPage, OrderSimpleResDTO.class);
        }

        //2.根据订单id列表查询订单
        orderPageQueryReqDTO.setOrdersIdList(ordersIdPage.getRecords());
        List<Orders> ordersList = queryAndSortOrdersListByIds(orderPageQueryReqDTO);
        List<OrderSimpleResDTO> orderSimpleResDTOList = BeanUtil.copyToList(ordersList, OrderSimpleResDTO.class);

        //3.封装响应结果
        return PageResult.<OrderSimpleResDTO>builder().total(ordersIdPage.getTotal()).pages(ordersIdPage.getPages()).list(orderSimpleResDTOList).build();
    }

    /**
     * 滚动分页查询
     *
     * @param currentUserId 当前用户id
     * @param ordersStatus  订单状态，0：待支付，100：派单中，200：待服务，300：服务中，500：订单完成，600：已取消，700：已关闭
     * @param sortBy        排序字段
     * @return 订单列表
     */
    @Override
    public List<OrderSimpleResDTO> consumerQueryList(Long currentUserId, Integer ordersStatus, Long sortBy) {
        //1.构件查询条件
        LambdaQueryWrapper<Orders> queryWrapper = Wrappers.<Orders>lambdaQuery().eq(ObjectUtils.isNotNull(ordersStatus), Orders::getOrdersStatus, ordersStatus).lt(ObjectUtils.isNotNull(sortBy), Orders::getSortBy, sortBy).eq(Orders::getUserId, currentUserId).eq(Orders::getDisplay, EnableStatusEnum.ENABLE.getStatus()).select(Orders::getId);
        Page<Orders> queryPage = new Page<>();
        queryPage.addOrder(OrderItem.desc(SORT_BY));
        queryPage.setSearchCount(false);

        //2.查询订单id列表
        Page<Orders> ordersPage = baseMapper.selectPage(queryPage, queryWrapper);
        if (ObjectUtil.isEmpty(ordersPage.getRecords())) {
            return new ArrayList<>();
        }

        //3.提取订单id列表
        List<Long> ordersIds = CollUtils.getFieldValues(ordersPage.getRecords(), Orders::getId);

        //4.通过缓存您查询订单列表
        return cacheHelper.batchGet(String.format(ORDERS, currentUserId), ordersIds, (objectIds, clazz) -> {
            List<Orders> ordersList = batchQuery(objectIds);
            if (CollUtils.isEmpty(ordersList)) {
                return new HashMap<>();
            }

            return ordersList.stream().collect(Collectors.toMap(Orders::getId, o -> BeanUtil.toBean(o, OrderSimpleResDTO.class)));
        }, OrderSimpleResDTO.class, ORDERS_PAGE_TTL);
    }


    /**
     * 订单评价
     *
     * @param ordersId 订单id
     */
    @Override
    @Transactional
    public void evaluationOrder(Long ordersId) {
        //查询订单详情
        Orders orders = queryById(ordersId);

        if (ObjectUtils.isNull(orders)) {
            throw new CommonException("订单不存在");
        }

        //更新订单评价状态
        LambdaUpdateWrapper<Orders> updateWrapper = Wrappers.<Orders>lambdaUpdate().eq(Orders::getId, ordersId).eq(Orders::getOrdersStatus, OrderStatusEnum.FINISHED.getStatus()).eq(Orders::getEvaluationStatus, EvaluationStatusEnum.WAIT_EVALUATE.getStatus()).set(Orders::getEvaluationStatus, EvaluationStatusEnum.COMPLETE_EVALUATION.getStatus());
        boolean result = super.update(updateWrapper);
        if (!result) {
            throw new DBException("更新评价状态失败");
        }

        //查询快照
        String jsonResult = orderStateMachine.getCurrentSnapshot(ordersId.toString());
        OrderSnapshotDTO orderSnapshotDTO = JSONUtil.toBean(jsonResult, OrderSnapshotDTO.class);

        //清除用户查询订单的的缓存
        String key = String.format(ORDERS, orderSnapshotDTO.getUserId());
        cacheHelper.remove(key, ordersId);

        //评价状态
        orderSnapshotDTO.setEvaluationStatus(EvaluationStatusEnum.COMPLETE_EVALUATION.getStatus());
        //保存快照
        orderStateMachine.saveSnapshot(orderSnapshotDTO.getUserId(), orderSnapshotDTO.getId().toString(), OrderStatusEnum.FINISHED, orderSnapshotDTO);


    }

    /**
     * 查询派单超时的订单
     *
     * @param count 订单数量
     * @return 订单列表
     */
    @Override
    public List<Orders> queryDispatchOverTimeOrdersList(Integer count) {
        LambdaQueryWrapper<Orders> queryWrapper = Wrappers.<Orders>lambdaQuery().eq(Orders::getOrdersStatus, OrderStatusEnum.DISPATCHING.getStatus()).lt(Orders::getServeStartTime, LocalDateTime.now()).gt(Orders::getId, 0).gt(Orders::getUserId, 0).orderByAsc(Orders::getUpdateTime);
        // 不用 last("LIMIT N")：与全局分页拦截器叠加成非法 SQL（见 05 清单 P1-3）；条数限制改由内存截断
        int maxRows = count == null ? 0 : Math.max(1, count);
        return baseMapper.selectList(queryWrapper).stream().limit(maxRows).toList();
    }

    /**
     * 异常订单池分页：派单连续失败转人工（isTransferManual=1）的订单
     *
     * @param reqDTO 分页查询条件
     * @return 异常订单分页
     */
    @Override
    public PageResult<ExceptionOrderResDTO> exceptionPage(ExceptionOrderPageReqDTO reqDTO) {
        //1.分页查询派单池转人工记录
        Page<OrdersDispatch> page = PageUtils.parsePageQuery(reqDTO, OrdersDispatch.class);
        LambdaQueryWrapper<OrdersDispatch> wrapper = Wrappers.<OrdersDispatch>lambdaQuery()
                .eq(OrdersDispatch::getIsTransferManual, 1)
                .eq(ObjectUtil.isNotEmpty(reqDTO.getCityCode()), OrdersDispatch::getCityCode, reqDTO.getCityCode())
                .like(ObjectUtil.isNotEmpty(reqDTO.getServeItemName()), OrdersDispatch::getServeItemName, reqDTO.getServeItemName())
                .orderByDesc(OrdersDispatch::getUpdateTime);
        Page<OrdersDispatch> dispatchPage = ordersDispatchMapper.selectPage(page, wrapper);

        //2.空结果直接返回
        if (ObjectUtil.isEmpty(dispatchPage.getRecords())) {
            return PageResult.<ExceptionOrderResDTO>builder()
                    .total(dispatchPage.getTotal()).pages(dispatchPage.getPages())
                    .list(Collections.emptyList()).build();
        }

        //3.批量查询订单，组装异常池条目
        List<Long> orderIds = dispatchPage.getRecords().stream().map(OrdersDispatch::getId).collect(Collectors.toList());
        Map<Long, Orders> ordersMap = batchQuery(orderIds).stream()
                .collect(Collectors.toMap(Orders::getId, o -> o, (a, b) -> a));
        List<ExceptionOrderResDTO> list = dispatchPage.getRecords().stream().map(dispatch -> {
            ExceptionOrderResDTO dto = new ExceptionOrderResDTO();
            BeanUtil.copyProperties(dispatch, dto);
            Orders orders = ordersMap.get(dispatch.getId());
            if (orders != null) {
                BeanUtil.copyProperties(orders, dto, "id", "serveItemId", "serveItemName", "serveItemImg",
                        "serveStartTime", "serveAddress", "cityCode", "purNum");
            }
            dto.setTransferManualTime(dispatch.getUpdateTime());
            return dto;
        }).collect(Collectors.toList());

        return PageResult.<ExceptionOrderResDTO>builder()
                .total(dispatchPage.getTotal()).pages(dispatchPage.getPages()).list(list).build();
    }

    /**
     * 异常池重新派单：复位转人工标记、清理失败计数与已派名单，重新放回派单 ZSet
     *
     * @param ordersId 订单id
     */
    @Override
    @Transactional
    public void redispatch(Long ordersId) {
        //1.校验订单存在且处于派单中
        Orders orders = this.getById(ordersId);
        if (orders == null) {
            throw new CommonException("订单不存在");
        }
        if (!OrderStatusEnum.DISPATCHING.getStatus().equals(orders.getOrdersStatus())) {
            throw new ForbiddenOperationException("当前订单状态不可重新派单");
        }
        OrdersDispatch dispatch = ordersDispatchMapper.selectById(ordersId);
        if (dispatch == null) {
            throw new CommonException("订单不在派单池中");
        }

        //2.复位转人工标记
        LambdaUpdateWrapper<OrdersDispatch> updateWrapper = Wrappers.<OrdersDispatch>lambdaUpdate()
                .eq(OrdersDispatch::getId, ordersId)
                .set(OrdersDispatch::getIsTransferManual, 0);
        ordersDispatchMapper.update(null, updateWrapper);

        //3.清理本轮失败计数与已派名单
        String cityCode = dispatch.getCityCode();
        redisTemplate.delete(failTimesKey(ordersId, cityCode));
        redisTemplate.delete(triedProvidersKey(ordersId, cityCode));

        //4.重新放回派单 ZSet，score 取当前秒级时间戳，下一轮可立即拉取
        redisTemplate.opsForZSet().add(DISPATCH_LIST, ordersId, DateUtils.getCurrentTime());
    }

    /**
     * 运营人工指派服务者/机构：复用抢单核心校验与扣库存链路
     *
     * @param reqDTO 指派入参
     */
    @Override
    public void assign(OrderAssignReqDTO reqDTO) {
        //1.校验订单存在且处于派单中
        Orders orders = this.getById(reqDTO.getOrdersId());
        if (orders == null) {
            throw new CommonException("订单不存在");
        }
        if (!OrderStatusEnum.DISPATCHING.getStatus().equals(orders.getOrdersStatus())) {
            throw new ForbiddenOperationException("当前订单状态不可人工指派");
        }

        //2.已生成服务单的订单不可重复指派
        OrdersServe serve = ordersServeManagerService.queryByOrdersId(reqDTO.getOrdersId());
        if (serve != null) {
            throw new ForbiddenOperationException("订单已生成服务单，不可重复指派");
        }

        //3.校验服务者类型：仅服务人员或机构
        Integer type = reqDTO.getServeProviderType();
        if (type == null || (type != UserType.WORKER && type != UserType.INSTITUTION)) {
            throw new BadRequestException("服务者类型非法，仅支持服务人员或机构");
        }

        //4.复用抢单核心链路（准入能力位/时段冲突/接单上限/Lua 扣库存/生成服务单/状态机）
        OrderSeizeReqDTO seizeReqDTO = new OrderSeizeReqDTO();
        seizeReqDTO.setSeizeId(reqDTO.getOrdersId());
        seizeReqDTO.setServeProviderId(reqDTO.getServeProviderId());
        seizeReqDTO.setServeProviderType(type);
        ordersSeizeApi.manualAssign(seizeReqDTO);
    }

    private String failTimesKey(Long dispatchId, String cityCode) {
        return String.format(ORDERS_DISPATCH_FAILD_TIMES, dispatchId, RedisUtils.getCityIndex(cityCode));
    }

    private String triedProvidersKey(Long dispatchId, String cityCode) {
        return String.format(ORDERS_DISPATCH_TRIED_PROVIDERS, dispatchId, RedisUtils.getCityIndex(cityCode));
    }
}
