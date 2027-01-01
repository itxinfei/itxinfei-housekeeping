package com.itxinfei.housekeeping.market.controller.operation;

import com.itxinfei.housekeeping.common.expcetions.BadRequestException;
import com.itxinfei.housekeeping.common.model.PageResult;
import com.itxinfei.housekeeping.market.model.domain.PassTemplate;
import com.itxinfei.housekeeping.market.model.dto.request.PassUserPageQueryReqDTO;
import com.itxinfei.housekeeping.market.model.dto.response.PassUserLedgerResDTO;
import com.itxinfei.housekeeping.market.model.dto.response.PassWriteOffResDTO;
import com.itxinfei.housekeeping.market.service.IPassService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * <p>
 * 运营端 - 次卡模板与发放（MK-CARD-001）
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-24
 */
@RestController("operationPassController")
@RequestMapping("/operation/pass")
@Tag(name = "运营端 - 次卡相关接口")
public class OperationPassController {

    @Resource
    private IPassService passService;

    @GetMapping("/template/list")
    @Operation(summary = "次卡模板列表")
    public List<PassTemplate> templateList() {
        return passService.listTemplates();
    }

    @PostMapping("/template/add")
    @Operation(summary = "新增次卡模板")
    public void addTemplate(@RequestBody PassTemplate template) {
        if (template.getTotalCount() == null || template.getTotalCount() <= 0) {
            throw new BadRequestException("总次数必须大于 0");
        }
        if (template.getDiscountRate() == null) {
            throw new BadRequestException("折扣率不能为空");
        }
        passService.addTemplate(template);
    }

    @DeleteMapping("/template/delete")
    @Operation(summary = "删除次卡模板")
    @Parameter(name = "id", description = "模板id", required = true)
    public void deleteTemplate(@NotNull(message = "id不能为空") @RequestParam("id") Long id) {
        passService.removeTemplate(id);
    }

    @PostMapping("/grant")
    @Operation(summary = "发放次卡给用户")
    @Parameter(name = "userId", description = "用户id", required = true)
    @Parameter(name = "templateId", description = "模板id", required = true)
    public void grant(@NotNull(message = "userId不能为空") @RequestParam("userId") Long userId,
                      @NotNull(message = "templateId不能为空") @RequestParam("templateId") Long templateId) {
        passService.grant(userId, templateId);
    }

    @GetMapping("/ledger")
    @Operation(summary = "次卡持有台账分页（按用户/模板/状态筛选）")
    public PageResult<PassUserLedgerResDTO> ledger(PassUserPageQueryReqDTO reqDTO) {
        return passService.ledgerPage(reqDTO);
    }

    @GetMapping("/{id}/records")
    @Operation(summary = "某张次卡的核销/回退流水")
    @Parameter(name = "id", description = "用户次卡id", required = true)
    public List<PassWriteOffResDTO> records(@PathVariable("id") Long id) {
        return passService.listWriteOffs(id);
    }
}
