package com.itxinfei.housekeeping.foundations.controller.operation;

import com.itxinfei.housekeeping.foundations.model.domain.ConfigChangeLog;
import com.itxinfei.housekeeping.foundations.model.dto.request.SysConfigSaveReqDTO;
import com.itxinfei.housekeeping.foundations.model.dto.response.SysConfigResDTO;
import com.itxinfei.housekeeping.foundations.service.ISysConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 运营端 - 参数中心（需求文档 13 §5 / 02 OP-CFG-004/005，GAP-CFG-005）
 * <p>
 * 页面结构：参数树（按域分组搜索）/ 生效范围切换 / 编辑（含范围校验）/ 变更历史 / 一键回滚。
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-10
 */
@Validated
@RestController("operationSysConfigController")
@RequestMapping("/operation/sys-config")
@Tag(name = "运营端 - 参数中心相关接口")
public class SysConfigController {

    @Resource
    private ISysConfigService sysConfigService;

    @GetMapping("/list")
    @Operation(summary = "配置项列表（keyword 匹配 key/中文名；cityCode 非空为城市视图，展示平台级+覆盖项）")
    public List<SysConfigResDTO> list(
            @Parameter(description = "搜索关键字（key 或中文名）") @RequestParam(value = "keyword", required = false) String keyword,
            @Parameter(description = "城市码（城市视图）") @RequestParam(value = "cityCode", required = false) String cityCode) {
        return sysConfigService.listForOperation(keyword, cityCode);
    }

    @PostMapping("/save")
    @Operation(summary = "保存配置（校验类型/范围/关联规则 + 写审计 + 发布变更事件，≤5 秒生效）")
    public void save(@Validated @RequestBody SysConfigSaveReqDTO reqDTO) {
        sysConfigService.save(reqDTO);
    }

    @GetMapping("/change-log")
    @Operation(summary = "变更历史（谁、何时、旧值、新值、原因）")
    public List<ConfigChangeLog> changeLog(
            @Parameter(description = "配置键") @RequestParam(value = "key", required = false) String key,
            @Parameter(description = "条数上限，默认 100") @RequestParam(value = "limit", required = false) Integer limit) {
        return sysConfigService.listChangeLog(key, limit);
    }

    @PostMapping("/rollback")
    @Operation(summary = "一键回滚：logId 非空回滚到该记录旧值，否则回滚到平台默认值")
    public void rollback(
            @Parameter(description = "配置键", required = true) @RequestParam("key") String key,
            @Parameter(description = "城市码（回滚城市覆盖项）") @RequestParam(value = "cityCode", required = false) String cityCode,
            @Parameter(description = "变更日志id") @RequestParam(value = "logId", required = false) Long logId,
            @Parameter(description = "回滚原因") @RequestParam(value = "reason", required = false) String reason) {
        sysConfigService.rollback(key, cityCode, logId, reason);
    }
}
