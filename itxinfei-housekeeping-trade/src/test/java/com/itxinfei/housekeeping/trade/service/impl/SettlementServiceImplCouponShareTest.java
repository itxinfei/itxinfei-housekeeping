package com.itxinfei.housekeeping.trade.service.impl;

import com.itxinfei.housekeeping.api.orders.dto.response.OrderCouponShareResDTO;
import com.itxinfei.housekeeping.api.orders.dto.response.OrderResDTO;
import com.itxinfei.housekeeping.api.orders.dto.response.PendingSettleServeResDTO;
import com.itxinfei.housekeeping.common.constants.UserType;
import com.itxinfei.housekeeping.trade.config.CommissionConfigReader;
import com.itxinfei.housekeeping.trade.enums.SettlementItemTypeEnum;
import com.itxinfei.housekeeping.trade.model.domain.SettlementItem;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/**
 * 结算券分摊计算规则单测（S4-A3 + 06 方案 §六，覆盖 AC-S4-013/014 计算核心）。
 *
 * <p>只测 {@code buildItems} 的纯计算逻辑：mock 配置读取，反射调私有方法，
 * 断言 item_type=6 负项、platform_subsidy、net 汇总与 cap 行为。</p>
 *
 * @author itxinfei（心飞为你飞）
 */
@ExtendWith(MockitoExtension.class)
class SettlementServiceImplCouponShareTest {

    @Mock
    private CommissionConfigReader configReader;

    @InjectMocks
    private SettlementServiceImpl settlementService;

    private static final Long ORDER_ID = 2309260000000000064L;
    private static final Long SERVE_ID = 1706574712655577088L;

    private PendingSettleServeResDTO serve(Long ordersId) {
        PendingSettleServeResDTO dto = new PendingSettleServeResDTO();
        dto.setId(SERVE_ID);
        dto.setOrdersId(ordersId);
        dto.setServeProviderId(88L);
        dto.setServeProviderType(UserType.INSTITUTION);
        dto.setCityCode("0755");
        dto.setOrdersAmount(new BigDecimal("200.00"));
        dto.setRealServeEndTime(LocalDateTime.now().minusDays(10));
        return dto;
    }

    private OrderResDTO order(BigDecimal totalAmount) {
        OrderResDTO dto = new OrderResDTO();
        dto.setId(ORDER_ID);
        dto.setTotalAmount(totalAmount);
        dto.setCityCode("0755");
        return dto;
    }

    private OrderCouponShareResDTO snapshot(BigDecimal paid, Integer issuer, BigDecimal rate) {
        OrderCouponShareResDTO dto = new OrderCouponShareResDTO();
        dto.setOrderId(ORDER_ID);
        dto.setCouponPaid(paid);
        dto.setCouponIssuer(issuer);
        dto.setCouponShareRate(rate);
        return dto;
    }

    /**
     * 反射调 buildItems，返回结果对象（含 items/couponShare/platformSubsidy）。
     */
    private Object invokeBuild(List<PendingSettleServeResDTO> group,
                               Map<Long, OrderResDTO> orderMap,
                               Map<Long, OrderCouponShareResDTO> snapshotMap,
                               Integer subjectType) {
        return ReflectionTestUtils.invokeMethod(settlementService, "buildItems",
                group, orderMap, snapshotMap, subjectType);
    }

    @SuppressWarnings("unchecked")
    private List<SettlementItem> itemsOf(Object buildResult) {
        return (List<SettlementItem>) ReflectionTestUtils.invokeMethod(buildResult, "getItems");
    }

    private BigDecimal bigDecimalOf(Object value) {
        return value == null ? null : new BigDecimal(value.toString());
    }

    /**
     * AC-S4-013：平台券 80 元、佣金 30 元、机构比例 30%：item_type=6 负项 24 元，
     * platformSubsidy = 80 − 24 = 56，net 汇总 200 − 30 − 24 = 146。
     */
    @Test
    void buildItems_agencySubject_platformCoupon_share30() {
        when(configReader.isCapByCommission()).thenReturn(true);
        when(configReader.getRate(any(), anyString())).thenReturn(new BigDecimal("0.15"));

        Map<Long, OrderResDTO> orderMap = new HashMap<>();
        orderMap.put(ORDER_ID, order(new BigDecimal("200.00")));
        Map<Long, OrderCouponShareResDTO> snapshotMap = new HashMap<>();
        snapshotMap.put(ORDER_ID, snapshot(new BigDecimal("80.00"), 1, new BigDecimal("0.30")));

        Object result = invokeBuild(Collections.singletonList(serve(ORDER_ID)), orderMap, snapshotMap, UserType.INSTITUTION);
        List<SettlementItem> items = itemsOf(result);

        assertEquals(2, items.size());
        SettlementItem income = items.get(0);
        assertEquals(SettlementItemTypeEnum.ORDER_INCOME.getCode(), income.getItemType());
        assertEquals(0, new BigDecimal("200.00").compareTo(income.getGross()));
        assertEquals(0, new BigDecimal("30.00").compareTo(income.getCommission()));

        SettlementItem share = items.get(1);
        assertEquals(SettlementItemTypeEnum.COUPON_SHARE.getCode(), share.getItemType());
        assertEquals(0, new BigDecimal("-24.00").compareTo(share.getNet()));

        BigDecimal sumNet = items.stream().map(SettlementItem::getNet).reduce(BigDecimal.ZERO, BigDecimal::add);
        assertEquals(0, new BigDecimal("146.00").compareTo(sumNet));

        assertEquals(0, new BigDecimal("24.00").compareTo(bigDecimalOf(ReflectionTestUtils.invokeMethod(result, "getCouponShare"))));
        assertEquals(0, new BigDecimal("56.00").compareTo(bigDecimalOf(ReflectionTestUtils.invokeMethod(result, "getPlatformSubsidy"))));
    }

    /**
     * AC-S4-014：capByCommission=true，分摊 80 超过佣金 12 → 按佣金封顶 12，超出 68 归平台。
     */
    @Test
    void buildItems_capByCommission_capsAtCommission() {
        when(configReader.isCapByCommission()).thenReturn(true);
        when(configReader.getRate(any(), anyString())).thenReturn(new BigDecimal("0.15"));

        Map<Long, OrderResDTO> orderMap = new HashMap<>();
        orderMap.put(ORDER_ID, order(new BigDecimal("80.00")));
        Map<Long, OrderCouponShareResDTO> snapshotMap = new HashMap<>();
        snapshotMap.put(ORDER_ID, snapshot(new BigDecimal("80.00"), 2, new BigDecimal("1.00")));

        Object result = invokeBuild(Collections.singletonList(serve(ORDER_ID)), orderMap, snapshotMap, UserType.INSTITUTION);
        List<SettlementItem> items = itemsOf(result);

        SettlementItem share = items.get(1);
        assertEquals(SettlementItemTypeEnum.COUPON_SHARE.getCode(), share.getItemType());
        assertEquals(0, new BigDecimal("-12.00").compareTo(share.getNet()));
        // 平台承担 = 80 − 12 = 68
        assertEquals(0, new BigDecimal("68.00").compareTo(bigDecimalOf(ReflectionTestUtils.invokeMethod(result, "getPlatformSubsidy"))));
    }

    /**
     * 个体主体：不生成 item_type=6，platformSubsidy 全额计入平台承担。
     */
    @Test
    void buildItems_staffSubject_noCouponShareItem() {
        when(configReader.isCapByCommission()).thenReturn(true);
        when(configReader.getRate(any(), anyString())).thenReturn(new BigDecimal("0.15"));

        Map<Long, OrderResDTO> orderMap = new HashMap<>();
        orderMap.put(ORDER_ID, order(new BigDecimal("200.00")));
        Map<Long, OrderCouponShareResDTO> snapshotMap = new HashMap<>();
        snapshotMap.put(ORDER_ID, snapshot(new BigDecimal("80.00"), 1, new BigDecimal("0.30")));

        Object result = invokeBuild(Collections.singletonList(serve(ORDER_ID)), orderMap, snapshotMap, UserType.WORKER);
        List<SettlementItem> items = itemsOf(result);

        assertEquals(1, items.size());
        assertEquals(SettlementItemTypeEnum.ORDER_INCOME.getCode(), items.get(0).getItemType());
        assertEquals(0, new BigDecimal("80.00").compareTo(bigDecimalOf(ReflectionTestUtils.invokeMethod(result, "getPlatformSubsidy"))));
        assertEquals(0, BigDecimal.ZERO.compareTo(bigDecimalOf(ReflectionTestUtils.invokeMethod(result, "getCouponShare"))));
    }

    /**
     * 无券订单：仅收入明细，不产生分摊，两个汇总额为 0。
     */
    @Test
    void buildItems_noCoupon_onlyIncomeItem() {
        when(configReader.isCapByCommission()).thenReturn(true);
        when(configReader.getRate(any(), anyString())).thenReturn(new BigDecimal("0.15"));

        Map<Long, OrderResDTO> orderMap = new HashMap<>();
        orderMap.put(ORDER_ID, order(new BigDecimal("200.00")));

        Object result = invokeBuild(Collections.singletonList(serve(ORDER_ID)), orderMap, new HashMap<>(), UserType.INSTITUTION);
        List<SettlementItem> items = itemsOf(result);

        assertEquals(1, items.size());
        assertEquals(SettlementItemTypeEnum.ORDER_INCOME.getCode(), items.get(0).getItemType());
        assertEquals(0, BigDecimal.ZERO.compareTo(bigDecimalOf(ReflectionTestUtils.invokeMethod(result, "getPlatformSubsidy"))));
    }
}
