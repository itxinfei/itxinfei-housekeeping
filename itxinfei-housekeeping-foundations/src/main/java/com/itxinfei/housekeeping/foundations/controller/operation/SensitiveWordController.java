package com.itxinfei.housekeeping.foundations.controller.operation;

import com.itxinfei.housekeeping.common.expcetions.BadRequestException;
import com.itxinfei.housekeeping.foundations.model.domain.SensitiveWord;
import com.itxinfei.housekeeping.foundations.service.ISensitiveWordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * <p>
 * 运营端 - 敏感词库维护（GAP-EVL-001）
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-24
 */
@RestController("operationSensitiveWordController")
@RequestMapping("/operation/sensitive-word")
@Tag(name = "运营端 - 敏感词库")
public class SensitiveWordController {

    @Resource
    private ISensitiveWordService sensitiveWordService;

    @GetMapping("/list")
    @Operation(summary = "敏感词列表")
    public List<SensitiveWord> list() {
        return sensitiveWordService.queryEnabledList();
    }

    @PostMapping("/add")
    @Operation(summary = "新增敏感词")
    @Parameter(name = "word", description = "敏感词", required = true)
    public void add(@RequestParam("word") String word,
                    @RequestParam(value = "remark", required = false) String remark) {
        if (!sensitiveWordService.add(word, remark)) {
            throw new BadRequestException("敏感词为空或已存在");
        }
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除敏感词")
    @Parameter(name = "id", description = "敏感词id", required = true)
    public void delete(@NotNull(message = "id不能为空") @RequestParam("id") Long id) {
        sensitiveWordService.removeById(id);
    }
}
