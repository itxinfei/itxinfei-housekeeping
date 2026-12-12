package com.itxinfei.housekeeping.es.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.itxinfei.housekeeping.common.utils.BeanUtils;
import com.itxinfei.housekeeping.common.utils.CollUtils;

import java.util.Map;

public class DocumentUtils {

    /**
     * 将对象转换为 JSON 字符串，供 ES Java API Client 使用
     * @param document 待转换对象
     * @return JSON 字符串，转换失败返回 null
     */
    public static <T> String convertToJson(T document) {
        Map<String, Object> map = BeanUtils.beanToMap(document);
        if (CollUtils.isEmpty(map)) {
            return null;
        }
        try {
            return new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(map);
        } catch (JsonProcessingException e) {
            return null;
        }
    }
}
