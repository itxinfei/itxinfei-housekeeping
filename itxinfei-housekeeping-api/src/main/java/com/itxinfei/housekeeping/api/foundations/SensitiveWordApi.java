package com.itxinfei.housekeeping.api.foundations;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

/**
 * 内部接口 - 敏感词库（GAP-EVL-001）
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-24
 */
@FeignClient(contextId = "itxinfei-housekeeping-foundations-sensitive-word", value = "itxinfei-housekeeping-foundations",
        path = "/foundations/inner/sensitive-word")
public interface SensitiveWordApi {

    /**
     * 查询启用中的敏感词列表
     *
     * @return 敏感词集合
     */
    @GetMapping("/enabled-words")
    List<String> enabledWords();
}
