package com.itxinfei.housekeeping.orders.manager.service;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.itxinfei.housekeeping.api.orders.dto.response.DiscountMyResDTO;
import com.itxinfei.housekeeping.orders.base.config.OrdersBaseConfigReader;
import com.itxinfei.housekeeping.orders.base.mapper.OrdersMapper;
import com.itxinfei.housekeeping.orders.base.model.domain.Orders;
import com.itxinfei.housekeeping.orders.manager.service.impl.DiscountTierServiceImpl;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockingDetails;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 阶梯折扣档位计算单测（S3-A2）。只验档位判定与升档牵引，不连库、不起 Spring 容器。
 *
 * @author itxinfei（心飞为你飞）
 */
class DiscountTierServiceImplTest {

    private static final String KEY_ENABLED = "marketing.pass.tier.enabled";
    private static final String KEY_WINDOW = "marketing.pass.tier.windowMonths";
    private static final String KEY_TH_T1 = "marketing.pass.tier.threshold.t1";
    private static final String KEY_TH_T2 = "marketing.pass.tier.threshold.t2";
    private static final String KEY_TH_T3 = "marketing.pass.tier.threshold.t3";
    private static final String KEY_RATE_T1 = "marketing.pass.tier.rate.t1";
    private static final String KEY_RATE_T2 = "marketing.pass.tier.rate.t2";
    private static final String KEY_RATE_T3 = "marketing.pass.tier.rate.t3";

    private OrdersMapper ordersMapper;
    private OrdersBaseConfigReader configReader;
    private DiscountTierServiceImpl service;

    /**
     * LambdaQueryWrapper 解析实体列需要 TableInfo 缓存；纯单测环境没有 MyBatis 启动流程，手工注册一次。
     */
    @BeforeAll
    static void initTableInfo() {
        MybatisConfiguration configuration = new MybatisConfiguration();
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(configuration, "");
        TableInfoHelper.initTableInfo(assistant, Orders.class);
    }

    @BeforeEach
    void setUp() {
        ordersMapper = mock(OrdersMapper.class);
        configReader = mock(OrdersBaseConfigReader.class);
        service = new DiscountTierServiceImpl();
        setField(service, "ordersMapper", ordersMapper);
        setField(service, "configReader", configReader);

        when(configReader.getBool(KEY_ENABLED, null, false)).thenReturn(true);
        when(configReader.getInt(KEY_WINDOW, null, 12)).thenReturn(12);
        when(configReader.getInt(KEY_TH_T3, null, 15)).thenReturn(15);
        when(configReader.getInt(KEY_TH_T2, null, 8)).thenReturn(8);
        when(configReader.getInt(KEY_TH_T1, null, 3)).thenReturn(3);
        when(configReader.getDecimal(KEY_RATE_T1, null, null)).thenReturn(new BigDecimal("0.95"));
        when(configReader.getDecimal(KEY_RATE_T2, null, null)).thenReturn(new BigDecimal("0.90"));
        when(configReader.getDecimal(KEY_RATE_T3, null, null)).thenReturn(new BigDecimal("0.85"));
    }

    private void setField(Object target, String name, Object value) {
        try {
            java.lang.reflect.Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            f.set(target, value);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private void completed(long n) {
        when(ordersMapper.selectCount(any())).thenReturn(n);
    }

    @Test
    void belowFirstThresholdReturnsNoDiscountAndNextGap() {
        completed(2L);
        DiscountMyResDTO dto = service.myDiscount(1001L);

        assertEquals(0, dto.getTier());
        assertEquals(new BigDecimal("1"), dto.getRate());
        assertEquals(new BigDecimal("0.95"), dto.getNextTierRate());
        assertEquals(1L, dto.getOrdersToNextTier());
        assertEquals(2L, dto.getCompletedOrders());
        assertEquals(Boolean.TRUE, dto.getEnabled());
    }

    @Test
    void thresholdBoundaryHitsFirstTier() {
        completed(3L);
        DiscountMyResDTO dto = service.myDiscount(1001L);

        assertEquals(1, dto.getTier());
        assertEquals(new BigDecimal("0.95"), dto.getRate());
        assertEquals(new BigDecimal("0.90"), dto.getNextTierRate());
        assertEquals(5L, dto.getOrdersToNextTier());
    }

    @Test
    void middleTierHit() {
        completed(9L);
        DiscountMyResDTO dto = service.myDiscount(1001L);

        assertEquals(2, dto.getTier());
        assertEquals(new BigDecimal("0.90"), dto.getRate());
        assertEquals(new BigDecimal("0.85"), dto.getNextTierRate());
        assertEquals(6L, dto.getOrdersToNextTier());
    }

    @Test
    void topTierHasNoNext() {
        completed(15L);
        DiscountMyResDTO dto = service.myDiscount(1001L);

        assertEquals(3, dto.getTier());
        assertEquals(new BigDecimal("0.85"), dto.getRate());
        assertNull(dto.getNextTierRate());
        assertNull(dto.getOrdersToNextTier());
    }

    @Test
    void countQueryCarriesWindowAndRefundFilter() {
        completed(0L);
        service.myDiscount(1001L);

        ArgumentCaptor<com.baomidou.mybatisplus.core.conditions.Wrapper<Orders>> captor =
                ArgumentCaptor.forClass(com.baomidou.mybatisplus.core.conditions.Wrapper.class);
        verify(ordersMapper).selectCount(captor.capture());
        String sqlSegment = String.valueOf(captor.getValue().getSqlSegment());
        assertTrue(sqlSegment.contains("user_id"), sqlSegment);
        assertTrue(sqlSegment.contains("orders_status"), sqlSegment);
        assertTrue(sqlSegment.contains("real_serve_end_time"), sqlSegment);
        assertTrue(sqlSegment.contains("refund_status"), sqlSegment);
    }

    @Test
    void disabledSwitchShortCircuitsToNoDiscount() {
        when(configReader.getBool(KEY_ENABLED, null, false)).thenReturn(false);
        DiscountMyResDTO dto = service.myDiscount(1001L);

        assertFalse(dto.getEnabled());
        assertEquals(0, dto.getTier());
        assertEquals(new BigDecimal("1"), dto.getRate());
        assertNull(dto.getNextTierRate());
        // 开关关闭时不应查库
        assertEquals(0, mockingDetails(ordersMapper).getInvocations().size());
    }

    @Test
    void resolveRateDelegatesToMyDiscount() {
        completed(9L);
        assertEquals(new BigDecimal("0.90"), service.resolveRate(1001L));
    }

    @Test
    void countZeroForInvalidUser() {
        assertEquals(0L, service.countCompletedInWindow(null, 12));
        assertEquals(0L, service.countCompletedInWindow(0L, 12));
        assertEquals(0L, service.countCompletedInWindow(-1L, 12));
        assertEquals(0, mockingDetails(ordersMapper).getInvocations().size());
    }

    @Test
    void missingRateConfigDropsThatTier() {
        when(configReader.getDecimal(KEY_RATE_T2, null, null)).thenReturn(null);
        completed(9L);
        DiscountMyResDTO dto = service.myDiscount(1001L);

        // 只配了门槛没配折扣的档位视为未启用：命中后落到下一档 t1=0.95，而不是当 1.00 白送
        assertEquals(1, dto.getTier());
        assertEquals(new BigDecimal("0.95"), dto.getRate());
        assertEquals(new BigDecimal("0.85"), dto.getNextTierRate());
        assertEquals(6L, dto.getOrdersToNextTier());
    }
}
