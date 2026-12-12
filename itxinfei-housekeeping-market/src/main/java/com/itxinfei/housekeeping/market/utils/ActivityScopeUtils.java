package com.itxinfei.housekeeping.market.utils;

import com.itxinfei.housekeeping.common.utils.ObjectUtils;
import com.itxinfei.housekeeping.market.model.domain.Activity;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 活动适用范围（城市/服务项）匹配工具（GAP-MK-006）。
 * 范围在 activity 表以逗号分隔字符串存储：空串/null 表示该维度不限（通用）。
 */
public class ActivityScopeUtils {

    private static final String SEPARATOR = ",";

    /**
     * 列表拼接为逗号分隔字符串；去空、去重、去空白；空集合返回 null。
     */
    public static <T> String join(List<T> list) {
        if (CollUtilsIsEmpty(list)) {
            return null;
        }
        LinkedHashSet<String> set = new LinkedHashSet<>();
        for (T item : list) {
            if (ObjectUtils.isNotNull(item)) {
                String value = String.valueOf(item).trim();
                if (!value.isEmpty()) {
                    set.add(value);
                }
            }
        }
        if (set.isEmpty()) {
            return null;
        }
        return String.join(SEPARATOR, set);
    }

    /**
     * 逗号分隔字符串拆为去空去重的字符串列表。
     */
    public static List<String> split(String scope) {
        if (scope == null || scope.trim().isEmpty()) {
            return new ArrayList<>();
        }
        return Arrays.stream(scope.split(SEPARATOR))
                .map(String::trim)
                .filter(v -> !v.isEmpty())
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * 逗号分隔字符串拆为去空去重的 Long 列表。
     */
    public static List<Long> splitLong(String scope) {
        return split(scope).stream()
                .map(Long::valueOf)
                .collect(Collectors.toList());
    }

    /**
     * 城市维度是否匹配：活动不限城市（空）直接通过；限定城市时入参 cityCode 必须命中。
     *
     * @param activity 活动
     * @param cityCode 上下文城市编码
     */
    public static boolean matchCity(Activity activity, String cityCode) {
        List<String> cities = split(activity.getCityCodes());
        if (cities.isEmpty()) {
            return true;
        }
        return cityCode != null && cities.contains(cityCode.trim());
    }

    /**
     * 服务项维度是否匹配：活动不限服务项（空）直接通过；限定服务项时入参 serveItemId 必须命中。
     *
     * @param activity    活动
     * @param serveItemId 上下文服务项id
     */
    public static boolean matchServeItem(Activity activity, Long serveItemId) {
        List<Long> items = splitLong(activity.getServeItemIds());
        if (items.isEmpty()) {
            return true;
        }
        return serveItemId != null && items.contains(serveItemId);
    }

    /**
     * 城市与服务项两个维度同时匹配（AND）；任一维度不限则该维度放行。
     */
    public static boolean matchScope(Activity activity, String cityCode, Long serveItemId) {
        return matchCity(activity, cityCode) && matchServeItem(activity, serveItemId);
    }

    private static <T> boolean CollUtilsIsEmpty(List<T> list) {
        return list == null || list.isEmpty();
    }
}
