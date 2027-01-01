package com.itxinfei.housekeeping.orders.history.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.alibaba.excel.EasyExcel;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.util.ObjectUtil;
import com.itxinfei.housekeeping.common.expcetions.BadRequestException;
import com.itxinfei.housekeeping.common.model.PageResult;
import com.itxinfei.housekeeping.common.utils.*;
import com.itxinfei.housekeeping.mvc.utils.UserContext;
import com.itxinfei.housekeeping.mysql.utils.PageUtils;
import com.itxinfei.housekeeping.orders.base.config.OrdersBaseConfigReader;
import com.itxinfei.housekeeping.orders.history.model.domain.HistoryOrders;
import com.itxinfei.housekeeping.orders.history.mapper.HistoryOrdersMapper;
import com.itxinfei.housekeeping.orders.history.model.domain.HistoryOrdersServe;
import com.itxinfei.housekeeping.orders.history.model.dto.excel.OrdersExportResDTO;
import com.itxinfei.housekeeping.orders.history.model.dto.request.HistoryOrdersListQueryReqDTO;
import com.itxinfei.housekeeping.orders.history.model.dto.request.HistoryOrdersPageQueryReqDTO;
import com.itxinfei.housekeeping.orders.history.model.dto.response.HistoryOrdersDetailResDTO;
import com.itxinfei.housekeeping.orders.history.model.dto.response.HistoryOrdersListResDTO;
import com.itxinfei.housekeeping.orders.history.model.dto.response.HistoryOrdersPageResDTO;
import com.itxinfei.housekeeping.orders.history.service.IHistoryOrdersServeSyncService;
import com.itxinfei.housekeeping.orders.history.service.IHistoryOrdersService;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.itxinfei.housekeeping.orders.history.service.IHistoryOrdersSyncService;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import static com.itxinfei.housekeeping.mvc.constants.HeaderConstants.BODY_PROCESSED;

/**
 * <p>
 * 订单表 服务实现类
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2023-09-11
 */
@Service
@Slf4j
public class HistoryOrdersServiceImpl extends ServiceImpl<HistoryOrdersMapper, HistoryOrders> implements IHistoryOrdersService {

    @Resource
    private IHistoryOrdersSyncService historyOrdersSyncService;

    @Resource
    private OrdersBaseConfigReader configReader;

    @Override
    public List<HistoryOrdersListResDTO> queryUserOrderForList(HistoryOrdersListQueryReqDTO historyOrdersListQueryReqDTO) {
        // 1.校验查询时间段不能超过1年
        checkSortTime(historyOrdersListQueryReqDTO.getMinSortTime(), historyOrdersListQueryReqDTO.getMaxSortTime());
        // 2.根据条件查询历史订单id列表
        // 2.1.计算排序字段最大值，lastSortTime用于滚动分页
        LocalDateTime maxSortTime = ObjectUtils.isNull(historyOrdersListQueryReqDTO.getLastSortTime()) ?
                historyOrdersListQueryReqDTO.getMaxSortTime() :
                DateUtils.getMin(historyOrdersListQueryReqDTO.getMaxSortTime(), historyOrdersListQueryReqDTO.getLastSortTime());
        LambdaQueryWrapper<HistoryOrders> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        // 2.2.查询条件
        lambdaQueryWrapper.eq(HistoryOrders::getUserId, UserContext.currentUserId())
                .ge(HistoryOrders::getSortTime, historyOrdersListQueryReqDTO.getMinSortTime())
                .le(HistoryOrders::getSortTime, maxSortTime);
        // 2.3.查询目标字段id
        lambdaQueryWrapper.select(HistoryOrders::getId);
        // 2.4.查询排序
        lambdaQueryWrapper.orderByDesc(HistoryOrders::getSortTime);
        // 2.5.数量限制：C 端滚动分页每页条数读参数中心 common.page.listSize，兜底 10
        int listSize = configReader.getInt("common.page.listSize", null, 10);
        // 2.6.查询历史订单，并判空；不用 last(" limit N")：与全局分页拦截器叠加成非法 SQL（见 05 清单 P1-3），条数限制改由内存截断
        List<HistoryOrders> historyOrders = baseMapper.selectList(lambdaQueryWrapper).stream().limit(listSize).toList();
        if(CollUtils.isEmpty(historyOrders)) {
            return new ArrayList<>();
        }
        // 3.根据订单id列表查询订单信息
        // 3.1.转换订单id列表
        List<Long> ids = historyOrders.stream().map(HistoryOrders::getId).collect(Collectors.toList());
        // 3.2.根据订单id列表批量查询订单信息
        List<HistoryOrders> historyOrdersAllInfo = baseMapper.selectBatchIds(ids);
        // 3.3.转换成dto，并返回
        return BeanUtils.copyToList(historyOrdersAllInfo, HistoryOrdersListResDTO.class);
    }

    /**
     * 单次导出条数上限（OP-ORD-005）。
     */
    private static final int EXPORT_LIMIT = 10000;

    @Override
    public void exportOrders(HistoryOrdersPageQueryReqDTO req, HttpServletResponse response) throws IOException {
        checkSortTime(req.getMinSortTime(), req.getMaxSortTime());
        LambdaQueryWrapper<HistoryOrders> wrapper = buildExportWrapper(req);
        Long total = baseMapper.selectCount(wrapper);
        if (total != null && total > EXPORT_LIMIT) {
            throw new BadRequestException("单次导出最多 " + EXPORT_LIMIT + " 条，当前符合条件 " + total + " 条，请缩小时间范围或增加筛选");
        }
        wrapper.orderByDesc(HistoryOrders::getSortTime);
        List<HistoryOrders> orders = baseMapper.selectList(wrapper).stream().limit(EXPORT_LIMIT).toList();
        List<OrdersExportResDTO> rows = orders.stream().map(this::toExportRow).collect(Collectors.toList());

        String fileName = LocalDateTimeUtil.format(req.getMinSortTime(), DatePattern.NORM_DATE_PATTERN)
                + "~" + LocalDateTimeUtil.format(req.getMaxSortTime(), DatePattern.NORM_DATE_PATTERN) + " 订单明细.xlsx";
        fileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8).replaceAll("\\+", "%20");

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        response.setHeader(BODY_PROCESSED, "1");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName);
        EasyExcel.write(response.getOutputStream(), OrdersExportResDTO.class).sheet("订单明细").doWrite(rows);
        log.info("订单明细导出完成：操作人={}，导出 {} 条", UserContext.currentUserId(), rows.size());
    }

    private LambdaQueryWrapper<HistoryOrders> buildExportWrapper(HistoryOrdersPageQueryReqDTO req) {
        LambdaQueryWrapper<HistoryOrders> wrapper = new LambdaQueryWrapper<>();
        wrapper.ge(HistoryOrders::getSortTime, req.getMinSortTime())
                .le(HistoryOrders::getSortTime, req.getMaxSortTime())
                .eq(ObjectUtils.isNotEmpty(req.getId()), HistoryOrders::getId, req.getId())
                .eq(StringUtils.isNotEmpty(req.getServeProviderStaffPhone()), HistoryOrders::getServeProviderStaffPhone, req.getServeProviderStaffPhone())
                .eq(ObjectUtils.isNotNull(req.getOrdersStatus()), HistoryOrders::getOrdersStatus, req.getOrdersStatus())
                .eq(ObjectUtils.isNotNull(req.getPayStatus()), HistoryOrders::getPayStatus, req.getPayStatus())
                .eq(ObjectUtils.isNotNull(req.getRefundStatus()), HistoryOrders::getRefundStatus, req.getRefundStatus());
        return wrapper;
    }

    private OrdersExportResDTO toExportRow(HistoryOrders o) {
        OrdersExportResDTO row = new OrdersExportResDTO();
        row.setId(o.getId());
        row.setPlaceOrderTime(fmt(o.getPlaceOrderTime()));
        row.setCityCode(o.getCityCode());
        row.setServeItemName(o.getServeItemName());
        row.setPurNum(o.getPurNum());
        row.setTotalAmount(o.getTotalAmount());
        row.setDiscountAmount(o.getDiscountAmount());
        row.setRealPayAmount(o.getRealPayAmount());
        row.setOrdersStatus(orderStatusLabel(o.getOrdersStatus()));
        row.setServeProviderType(providerTypeLabel(o.getServeProviderType()));
        row.setServeProviderId(o.getServeProviderId());
        row.setServeStartTime(fmt(o.getServeStartTime()));
        row.setRealServeStartTime(fmt(o.getRealServeStartTime()));
        row.setRealServeEndTime(fmt(o.getRealServeEndTime()));
        row.setCancelReason(o.getCancelReason());
        row.setRefundStatus(refundStatusLabel(o.getRefundStatus()));
        return row;
    }

    private String fmt(LocalDateTime time) {
        return ObjectUtil.isNull(time) ? "" : LocalDateTimeUtil.format(time, DatePattern.NORM_DATETIME_PATTERN);
    }

    private String orderStatusLabel(Integer status) {
        if (status == null) return "";
        return switch (status) {
            case 500 -> "完成";
            case 600 -> "已取消";
            case 700 -> "已关闭";
            default -> String.valueOf(status);
        };
    }

    private String providerTypeLabel(Integer type) {
        if (type == null) return "";
        return switch (type) {
            case 2 -> "服务人员";
            case 3 -> "机构";
            default -> String.valueOf(type);
        };
    }

    private String refundStatusLabel(Integer status) {
        if (status == null) return "";
        return switch (status) {
            case 0 -> "发起退款";
            case 1 -> "退款中";
            case 2 -> "退款成功";
            case 3 -> "退款失败";
            default -> String.valueOf(status);
        };
    }

    @Override
    public PageResult<HistoryOrdersPageResDTO> queryForPage(HistoryOrdersPageQueryReqDTO historyOrdersPageQueryReqDTO) {
        // 1.校验查询时间段不能超过1年
        checkSortTime(historyOrdersPageQueryReqDTO.getMinSortTime(), historyOrdersPageQueryReqDTO.getMaxSortTime());
        // 2.查询历史订单分页列表数据
        PageResult<HistoryOrdersPageResDTO> historyOrdersPageResDTOPageResult = queryOrderByCondition(historyOrdersPageQueryReqDTO);
        return historyOrdersPageResDTOPageResult;
    }

    @Override
    public HistoryOrdersDetailResDTO getDetailById(Long id) {
        HistoryOrdersDetailResDTO historyOrdersDetailResDTO = new HistoryOrdersDetailResDTO();
        // 1.查询订单信息
        HistoryOrders historyOrders = baseMapper.selectById(id);
        // 判空
        if(ObjectUtils.isNull(historyOrders)){
            return historyOrdersDetailResDTO;
        }
        // 2.数据转换 订单状态 500：订单完成，600：已取消（未支付），700：已关闭（有支付，且退款）
        // 2.1.订单信息
        HistoryOrdersDetailResDTO.OrderInfo orderInfo = BeanUtils.toBean(historyOrders, HistoryOrdersDetailResDTO.OrderInfo.class);
        historyOrdersDetailResDTO.setOrderInfo(orderInfo);

        // 2.2.服务信息、支付信息
        if(historyOrders.getOrdersStatus() == 500 || historyOrders.getOrdersStatus() == 700) {
            HistoryOrdersDetailResDTO.PayInfo payInfo = BeanUtils.toBean(historyOrders, HistoryOrdersDetailResDTO.PayInfo.class);
            historyOrdersDetailResDTO.setPayInfo(payInfo);
        }

        // 2.3.退款信息
        if(historyOrders.getOrdersStatus() == 700){
            HistoryOrdersDetailResDTO.RefundInfo refundInfo = BeanUtils.toBean(historyOrders, HistoryOrdersDetailResDTO.RefundInfo.class);
            historyOrdersDetailResDTO.setRefundInfo(refundInfo);
        }

        // 2.4.取消信息
        if(historyOrders.getOrdersStatus() == 600 || historyOrders.getOrdersStatus() == 700) {
            HistoryOrdersDetailResDTO.CancelInfo cancelInfo = BeanUtils.toBean(historyOrders, HistoryOrdersDetailResDTO.CancelInfo.class);
            historyOrdersDetailResDTO.setCancelInfo(cancelInfo);
        }
        // 2.5.服务信息
        HistoryOrdersDetailResDTO.ServeInfo serveInfo = BeanUtils.toBean(historyOrders, HistoryOrdersDetailResDTO.ServeInfo.class);
        historyOrdersDetailResDTO.setServeInfo(serveInfo);

        // 2.6.状态流程信息
        List<HistoryOrdersDetailResDTO.OrdersProgress> ordersPresses = new ArrayList<>();
        if(historyOrders.getOrdersStatus().equals(600)) {
            // 待支付节点
            ordersPresses.add(new HistoryOrdersDetailResDTO.OrdersProgress(0, historyOrders.getPlaceOrderTime()));
        }
        // 已支付节点
        ordersPresses.add(new HistoryOrdersDetailResDTO.OrdersProgress(100, historyOrders.getPayTime()));
        // 派单完成
        ordersPresses.add(new HistoryOrdersDetailResDTO.OrdersProgress(200, historyOrders.getDispatchTime()));
        // 服务完成时间
        ordersPresses.add(new HistoryOrdersDetailResDTO.OrdersProgress(500, historyOrders.getRealServeEndTime()));
        // 异常节点关闭/取消
        ordersPresses.add(new HistoryOrdersDetailResDTO.OrdersProgress(historyOrders.getOrdersStatus(), historyOrders.getCancelTime()));
        // 2.7.过滤掉无时间的节点
        ordersPresses = ordersPresses.stream()
                .filter(ordersPress -> ordersPress.getDateTime() != null)
                // 按照升序排序
                .sorted(Comparator.comparing(HistoryOrdersDetailResDTO.OrdersProgress::getDateTime))
                .collect(Collectors.toList());
        historyOrdersDetailResDTO.setOrdersProgresses(ordersPresses);

        // 2.8.返回历史订单明细
        return historyOrdersDetailResDTO;
    }

    @Override
    public List<Long> queryExistIdsByIds(List<Long> ids) {
        List<HistoryOrders> historyOrders = baseMapper.selectBatchIds(ids);
        if(CollUtils.isEmpty(historyOrders)) {
            return new ArrayList<>();
        }
        return historyOrders.stream()
                .map(HistoryOrders::getId)
                .collect(Collectors.toList());
    }

    @Override
    public void migrate() {
        log.debug("历史订单迁移开始...");
        // 查询时间开始坐标
        int offset = 0;
        int perNum = 1000;
        // 昨天开始时间
        LocalDateTime yesterDayStartTime = DateUtils.getDayStartTime(DateUtils.now().minusDays(1));
        // 昨天结束时间
        LocalDateTime yesterDayEndTime = DateUtils.getDayEndTime(DateUtils.now().minusDays(1));

        // 统计待迁移数据数量
        Integer total = historyOrdersSyncService.countBySortTime(yesterDayStartTime, yesterDayEndTime);
        if (total == null || total <= 0) {
            return;
        }

        // 分批次迁移（SQL 左连历史表排除已存在记录，幂等可重入）
        while (offset < total) {
            baseMapper.migrate(yesterDayStartTime, yesterDayEndTime, offset, perNum);
            offset += perNum;
        }
        log.debug("历史订单迁移结束。");
    }

    @Override
    public void deleteMigrated() {
        // 昨天开始时间
        LocalDateTime yesterDayStartTime = DateUtils.getDayStartTime(DateUtils.now().minusDays(1));
        // 昨天结束时间
        LocalDateTime yesterDayEndTime = DateUtils.getDayEndTime(DateUtils.now().minusDays(1));

        // 1.校验是否可以删除已迁移订单
        // 查询即将删除的数据数量
        Integer totalOfDelete = historyOrdersSyncService.countBySortTime(yesterDayStartTime, yesterDayEndTime);
        if(totalOfDelete <= 0) {
            log.debug("无迁移的订单数据需要删除");
            return;
        }
        // 查询已经迁移的数量
//        Integer totalMigrated = lambdaQuery().le(HistoryOrders::getSortTime, yesterDayEndTime)
//                .count();
        Long totalMigrated = lambdaQuery().between(HistoryOrders::getSortTime, yesterDayStartTime, yesterDayEndTime)
                .count();
        if (NumberUtils.null2Zero(totalMigrated) <= 0 || totalOfDelete > totalMigrated) {
            log.error("订单未完全迁移，同步数据删除失败");
            return;
        }

        // 2.删除已经迁移数据
        historyOrdersSyncService.deleteBySortTime(yesterDayStartTime, yesterDayEndTime);
    }
//    /**
//     * 根据订单id直接查询历史订单信息
//     * @param historyOrdersPageQueryReqDTO
//     * @return
//     */
//    private PageResult<HistoryOrdersPageResDTO> queryOrderById(HistoryOrdersPageQueryReqDTO historyOrdersPageQueryReqDTO) {
//        // 1.查询订单信息
//        HistoryOrders historyOrders = baseMapper.selectById(historyOrdersPageQueryReqDTO.getId());
//        // 2.判空 + 订单是否符合条件校验
//        if( //判空
//                ObjectUtils.isNull(historyOrders) ||
//                // 订单排序字段值超出查询时间范围
//                historyOrders.getSortTime().isBefore(historyOrdersPageQueryReqDTO.getMinSortTime()) ||
//                historyOrders.getSortTime().isAfter(historyOrdersPageQueryReqDTO.getMaxSortTime()) ||
//                // 订单状态和查询状态不一致
//                ObjectUtils.isNotNull(historyOrdersPageQueryReqDTO.getOrdersStatus()) && !historyOrdersPageQueryReqDTO.getOrdersStatus().equals(historyOrders.getOrdersStatus()) ||
//                // 服务人员手机号和订单服务人员手机号不一致
//                StringUtils.isNotEmpty(historyOrdersPageQueryReqDTO.getServeProviderStaffPhone()) && !historyOrdersPageQueryReqDTO.getServeProviderStaffPhone().equals(historyOrders.getServeProviderStaffPhone())){
//            return PageResult.of(new ArrayList<>(), historyOrdersPageQueryReqDTO.getPageSize().intValue(), 0L, 0L);
//        }
//        // 3.历史订单转化，并返回信息
//        HistoryOrdersPageResDTO historyOrdersPageResDTO = BeanUtils.toBean(historyOrders, HistoryOrdersPageResDTO.class);
//        return PageResult.of(CollUtils.singletonList(historyOrdersPageResDTO), historyOrdersPageQueryReqDTO.getPageSize().intValue(), 1L, 1L);
//    }

    private PageResult<HistoryOrdersPageResDTO> queryOrderByCondition(HistoryOrdersPageQueryReqDTO historyOrdersPageQueryReqDTO) {
        // 1.根据条件查询订单id列表
        LambdaQueryWrapper<HistoryOrders> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        // 1.1.查询条件
        lambdaQueryWrapper.ge(HistoryOrders::getSortTime, historyOrdersPageQueryReqDTO.getMinSortTime())
                .le(HistoryOrders::getSortTime, historyOrdersPageQueryReqDTO.getMaxSortTime())
                .eq(ObjectUtils.isNotEmpty(historyOrdersPageQueryReqDTO.getId()),HistoryOrders::getId,historyOrdersPageQueryReqDTO.getId())
                .eq(StringUtils.isNotEmpty(historyOrdersPageQueryReqDTO.getServeProviderStaffPhone()), HistoryOrders::getServeProviderStaffPhone, historyOrdersPageQueryReqDTO.getServeProviderStaffPhone())
                .eq(ObjectUtils.isNotNull(historyOrdersPageQueryReqDTO.getOrdersStatus()), HistoryOrders::getOrdersStatus, historyOrdersPageQueryReqDTO.getOrdersStatus())
                .eq(ObjectUtils.isNotNull(historyOrdersPageQueryReqDTO.getPayStatus()), HistoryOrders::getPayStatus, historyOrdersPageQueryReqDTO.getPayStatus())
                .eq(ObjectUtils.isNotNull(historyOrdersPageQueryReqDTO.getRefundStatus()), HistoryOrders::getRefundStatus, historyOrdersPageQueryReqDTO.getRefundStatus());
        // 1.2.查询目标字段
        lambdaQueryWrapper.select(HistoryOrders::getId);

        // 1.3.排序字段
        lambdaQueryWrapper.orderByDesc(HistoryOrders::getSortTime);

        // 1.4.历史订单分页信息
        Page<HistoryOrders> historyOrdersPage = PageUtils.parsePageQuery(historyOrdersPageQueryReqDTO, HistoryOrders.class);

        // 1.5.查询历史订单列表（订单信息只包含id）
        historyOrdersPage = baseMapper.selectPage(historyOrdersPage, lambdaQueryWrapper);

        // 1.6.订单信息判空
        if(PageUtils.isEmpty(historyOrdersPage)) {
            return PageResult.of(new ArrayList<>(),
                    historyOrdersPageQueryReqDTO.getPageSize().intValue(),
                    historyOrdersPage.getPages(),
                    historyOrdersPage.getTotal());
        }
        // 2.更加历史订单id列表查询订单信息
        // 2.1.转化历史订单id列表
        List<Long> ids = historyOrdersPage.getRecords()
                .stream().map(HistoryOrders::getId)
                .collect(Collectors.toList());
        // 2.2.查询历史订单列表
        List<HistoryOrders> historyOrders = baseMapper.selectBatchIds(ids);
        // 2.3.历史订单列表转化成dto
        List<HistoryOrdersPageResDTO> historyOrdersPageResDTOS = historyOrders.stream()
                .sorted(Comparator.comparing(HistoryOrders::getSortTime).reversed())
                .map(historyOrder -> BeanUtils.toBean(historyOrder, HistoryOrdersPageResDTO.class))
                .collect(Collectors.toList());
        // 2.4.返回分页数据
        return PageResult.of(historyOrdersPageResDTOS,
                historyOrdersPageQueryReqDTO.getPageSize().intValue(),
                historyOrdersPage.getPages(),
                historyOrdersPage.getTotal());
    }
    /**
     * 校验查询时间段是否合法
     * @param minSortTime
     * @param maxSortTime
     */
    private void checkSortTime(LocalDateTime minSortTime, LocalDateTime maxSortTime) {
        // 1.1.校验时间段
        if(maxSortTime == null || minSortTime == null) {
            throw new BadRequestException("查询时间段不能为空");
        }
        // 1.2.查询时间段不合法
        if(minSortTime.isAfter(maxSortTime)){
            throw new BadRequestException("查询时间段不合法");
        }
        // 1.3.查询时间段不得超过365天
        if(DateUtils.between(minSortTime, maxSortTime).toDays() > 365){
            throw new BadRequestException("最多支持查询365天的历史订单");
        }
    }
}
