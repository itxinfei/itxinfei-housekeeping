package com.itxinfei.housekeeping.market.utils;

import com.itxinfei.housekeeping.market.model.domain.Activity;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 活动适用范围匹配工具单测（GAP-MK-006）。
 */
class ActivityScopeUtilsTest {

    private Activity activity(String cityCodes, String serveItemIds) {
        Activity a = new Activity();
        a.setCityCodes(cityCodes);
        a.setServeItemIds(serveItemIds);
        return a;
    }

    @Test
    void emptyScopeIsUniversal() {
        Activity a = activity(null, null);
        assertTrue(ActivityScopeUtils.matchScope(a, "421100", 1001L));
        assertTrue(ActivityScopeUtils.matchScope(a, null, null));
    }

    @Test
    void cityMatch() {
        Activity a = activity("421100,420100", null);
        assertTrue(ActivityScopeUtils.matchCity(a, "421100"));
        assertFalse(ActivityScopeUtils.matchCity(a, "110100"));
        // 限定城市但上下文无城市码 → 不匹配
        assertFalse(ActivityScopeUtils.matchCity(a, null));
    }

    @Test
    void serveItemMatch() {
        Activity a = activity(null, "1001,1002");
        assertTrue(ActivityScopeUtils.matchServeItem(a, 1002L));
        assertFalse(ActivityScopeUtils.matchServeItem(a, 2000L));
        assertFalse(ActivityScopeUtils.matchServeItem(a, null));
    }

    @Test
    void scopeIsAnd() {
        Activity a = activity("421100", "1001");
        // 城市命中但服务项不符 → 不匹配
        assertFalse(ActivityScopeUtils.matchScope(a, "421100", 2000L));
        // 服务项命中但城市不符 → 不匹配
        assertFalse(ActivityScopeUtils.matchScope(a, "110100", 1001L));
        // 双命中 → 匹配
        assertTrue(ActivityScopeUtils.matchScope(a, "421100", 1001L));
    }

    @Test
    void joinAndSplitRoundTrip() {
        List<String> cities = Arrays.asList("421100", " 420100 ", "421100");
        String joined = ActivityScopeUtils.join(cities);
        assertEquals("421100,420100", joined);
        assertEquals(Arrays.asList("421100", "420100"), ActivityScopeUtils.split(joined));
        assertEquals(Arrays.asList(1001L, 1002L), ActivityScopeUtils.splitLong("1001,1002"));
        assertNull(ActivityScopeUtils.join(null));
        assertTrue(ActivityScopeUtils.split(null).isEmpty());
    }
}
