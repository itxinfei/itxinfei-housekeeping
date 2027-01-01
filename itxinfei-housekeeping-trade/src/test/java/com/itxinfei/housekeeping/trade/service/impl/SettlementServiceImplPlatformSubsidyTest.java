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
 * 结算平台补贴计算规则单测（07 方案 §五，覆盖 AC-07-003 / AC-07-004 计算核心）。
 *
 * <p>只测 {@code buildItems} 的纯计算逻辑：mock 配置读取，反射调私有方法，
 * 断言 item_type=5 明细的 subsidy_amount、remark，以及"补贴不进 gross/net"红线。</p>
 *
 * @author itxinfei（心飞为你飞）
 */
@ExtendWith(MockitoExtension.class)
class SettlementServiceImplPlatformSubsidyTest {

    @Mock
    private CommissionConfigReader configReader;

    @InjectMocks
    private SettlementServiceImpl settlementService;

    private static final Long ORDER_ID = 2611260000000000003L;
    private static final Long SERVE_ID = 1706574712655577088L;

    private PendingSettleServeResDTO serve(Long ordersId) {
        PendingSettleServeResDTO dto = new PendingSettleServeResDTO();
        dto.setId(SERVE_ID);
        dto.setOrdersId(ordersId);
        dto.setServeProviderId(88L);
        dto.setServeProviderType(UserType.INSTITUTION);
        dto.setCityCode("0755");
        dto.setOrdersAmount(new BigDecimal("120.00"));
        dto.setRealServeEndTime(LocalDateTime.now().minusDays(10));
        return dto;
    }

    /**
     * 订单：totalAmount=120（服务费 100 + 上门费 20），佣金率 15%。
     */
    private OrderResDTO order(Long passId, String discountAmount, String passDiscount, String freeVisit) {
        OrderResDTO dto = new OrderResDTO();
        dto.setId(ORDER_ID);
        dto.setTotalAmount(new BigDecimal("120.00"));
        dto.setCityCode("0755");
        dto.setPassId(passId);
        dto.setDiscountAmount(discountAmount == null ? null : new BigDecimal(discountAmount));
        dto.setPassDiscountAmount(passDiscount == null ? null : new BigDecimal(passDiscount));
        dto.setFreeVisitFeeAmount(freeVisit == null ? null : new BigDecimal(freeVisit));
        return dto;
    }

    private Object invokeBuild(List<PendingSettleServeResDTO> group,
                               Map<Long, OrderResDTO> orderMap,
                               Integer subjectType) {
        return ReflectionTestUtils.invokeMethod(settlementService, "buildItems",
                group, orderMap, Collections.emptyMap(), subjectType);
    }

    @SuppressWarnings("unchecked")
    private List<SettlementItem> itemsOf(Object buildResult) {
        return (List<SettlementItem>) ReflectionTestUtils.invokeMethod(buildResult, "getItems");
    }

    private BigDecimal bigDecimalOf(Object value) {
        return value == null ? null : new BigDecimal(value.toString());
    }

    private List<SettlementItem> subsidyItems(List<SettlementItem> items) {
        return items.stream()
                .filter(i -> SettlementItemTypeEnum.PLATFORM_SUBSIDY.getCode() == i.getItemType())
                .toList();
    }

    /**
     * AC-07-003：8 折免上门次卡单，pass_discount=20、free_visit=20 → 两条 item_type=5
     * （次卡权益折扣 20 + 免上门费补贴 20），platform_subsidy=40；
     * 红线：Σgross 仍为订单收入 120，Σnet 仍为服务者净额 102，补贴不进汇总。
     */
    @Test
    void buildItems_passDiscountAndFreeVisit_twoSubsidyItems() {
        when(configReader.isCapByCommission()).thenReturn(true);
        when(configReader.getRate(any(), anyString())).thenReturn(new BigDecimal("0.15"));

        Map<Long, OrderResDTO> orderMap = new HashMap<>();
        orderMap.put(ORDER_ID, order(1700000000000000002L, "40.00", "20.00", "20.00"));

        Object result = invokeBuild(Collections.singletonList(serve(ORDER_ID)), orderMap, UserType.INSTITUTION);
        List<SettlementItem> items = itemsOf(result);
        List<SettlementItem> subsidy = subsidyItems(items);

        assertEquals(2, subsidy.size());
        assertEquals(0, new BigDecimal("20.00").compareTo(subsidy.get(0).getSubsidyAmount()));
        assertEquals("次卡权益折扣", subsidy.get(0).getRemark());
        assertEquals(0, new BigDecimal("20.00").compareTo(subsidy.get(1).getSubsidyAmount()));
        assertEquals("免上门费补贴", subsidy.get(1).getRemark());

        // 补贴行的 gross/commission/net 恒为 0
        for (SettlementItem item : subsidy) {
            assertEquals(0, BigDecimal.ZERO.compareTo(item.getGross()));
            assertEquals(0, BigDecimal.ZERO.compareTo(item.getNet()));
            assertEquals(0, BigDecimal.ZERO.compareTo(item.getCommission()));
        }

        BigDecimal sumGross = items.stream().map(SettlementItem::getGross).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal sumNet = items.stream().map(SettlementItem::getNet).reduce(BigDecimal.ZERO, BigDecimal::add);
        assertEquals(0, new BigDecimal("120.00").compareTo(sumGross));
        assertEquals(0, new BigDecimal("102.00").compareTo(sumNet));

        assertEquals(0, new BigDecimal("40.00").compareTo(bigDecimalOf(ReflectionTestUtils.invokeMethod(result, "getPlatformSubsidy"))));
        assertEquals(0, BigDecimal.ZERO.compareTo(bigDecimalOf(ReflectionTestUtils.invokeMethod(result, "getCouponShare"))));
    }

    /**
     * AC-07-004：新列上线前的历史次卡单，只有合计 discount_amount=40 → 兜底记一条
     * 「次卡权益折扣」40，不重复生成、不丢数。
     */
    @Test
    void buildItems_legacyOrder_fallbackToOneDiscountItem() {
        when(configReader.isCapByCommission()).thenReturn(true);
        when(configReader.getRate(any(), anyString())).thenReturn(new BigDecimal("0.15"));

        Map<Long, OrderResDTO> orderMap = new HashMap<>();
        orderMap.put(ORDER_ID, order(1700000000000000002L, "40.00", null, null));

        Object result = invokeBuild(Collections.singletonList(serve(ORDER_ID)), orderMap, UserType.INSTITUTION);
        List<SettlementItem> items = itemsOf(result);
        List<SettlementItem> subsidy = subsidyItems(items);

        assertEquals(1, subsidy.size());
        assertEquals(0, new BigDecimal("40.00").compareTo(subsidy.get(0).getSubsidyAmount()));
        assertEquals("次卡权益折扣（历史单兜底：取 discountAmount）", subsidy.get(0).getRemark());
        assertEquals(0, new BigDecimal("40.00").compareTo(bigDecimalOf(ReflectionTestUtils.invokeMethod(result, "getPlatformSubsidy"))));
    }

    /**
     * 只折扣不免上门：free_visit_fee_amount=0 → 只生成一条折扣补贴。
     */
    @Test
    void buildItems_discountWithoutFreeVisit_onlyOneItem() {
        when(configReader.isCapByCommission()).thenReturn(true);
        when(configReader.getRate(any(), anyString())).thenReturn(new BigDecimal("0.15"));

        Map<Long, OrderResDTO> orderMap = new HashMap<>();
        orderMap.put(ORDER_ID, order(1700000000000000002L, "20.00", "20.00", "0.00"));

        Object result = invokeBuild(Collections.singletonList(serve(ORDER_ID)), orderMap, UserType.INSTITUTION);
        List<SettlementItem> subsidy = subsidyItems(itemsOf(result));

        assertEquals(1, subsidy.size());
        assertEquals("次卡权益折扣", subsidy.get(0).getRemark());
        assertEquals(0, new BigDecimal("20.00").compareTo(bigDecimalOf(ReflectionTestUtils.invokeMethod(result, "getPlatformSubsidy"))));
    }

    /**
     * 非次卡单即使有 discount_amount 也不生成补贴（避免把普通优惠误记成平台补贴）。
     */
    @Test
    void buildItems_nonPassOrder_noSubsidyItem() {
        when(configReader.isCapByCommission()).thenReturn(true);
        when(configReader.getRate(any(), anyString())).thenReturn(new BigDecimal("0.15"));

        Map<Long, OrderResDTO> orderMap = new HashMap<>();
        orderMap.put(ORDER_ID, order(null, "30.00", null, null));

        Object result = invokeBuild(Collections.singletonList(serve(ORDER_ID)), orderMap, UserType.INSTITUTION);
        List<SettlementItem> items = itemsOf(result);

        assertEquals(1, items.size());
        assertEquals(SettlementItemTypeEnum.ORDER_INCOME.getCode(), items.get(0).getItemType());
        assertEquals(0, BigDecimal.ZERO.compareTo(bigDecimalOf(ReflectionTestUtils.invokeMethod(result, "getPlatformSubsidy"))));
    }
}
