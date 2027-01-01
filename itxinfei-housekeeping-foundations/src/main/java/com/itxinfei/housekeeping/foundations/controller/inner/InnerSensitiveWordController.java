package com.itxinfei.housekeeping.foundations.controller.inner;

import com.itxinfei.housekeeping.api.foundations.SensitiveWordApi;
import com.itxinfei.housekeeping.common.utils.StringUtils;
import com.itxinfei.housekeeping.foundations.model.domain.SensitiveWord;
import com.itxinfei.housekeeping.foundations.service.ISensitiveWordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * <p>
 * 内部接口 - 敏感词库（GAP-EVL-001）
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-24
 */
@RestController
@RequestMapping("/inner/sensitive-word")
@Tag(name = "内部接口 - 敏感词库")
public class InnerSensitiveWordController implements SensitiveWordApi {

    @Resource
    private ISensitiveWordService sensitiveWordService;

    @Override
    @GetMapping("/enabled-words")
    @Operation(summary = "查询启用中的敏感词列表")
    public List<String> enabledWords() {
        return sensitiveWordService.queryEnabledList().stream()
                .map(SensitiveWord::getWord)
                .filter(StringUtils::isNotEmpty)
                .distinct()
                .toList();
    }
}
