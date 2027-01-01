package com.itxinfei.housekeeping.customer.controller.agency;





import com.itxinfei.housekeeping.api.customer.dto.request.InstitutionStaffPageQueryReqDTO;

import com.itxinfei.housekeeping.api.customer.dto.response.InstitutionStaffResDTO;

import com.itxinfei.housekeeping.common.model.CurrentUserInfo;

import com.itxinfei.housekeeping.common.model.PageResult;

import com.itxinfei.housekeeping.customer.model.dto.request.InstitutionStaffUpsertReqDTO;

import com.itxinfei.housekeeping.customer.model.dto.response.InstitutionStaffSimpleResDTO;

import com.itxinfei.housekeeping.customer.service.IInstitutionStaffService;

import com.itxinfei.housekeeping.mvc.utils.UserContext;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Parameter;

import io.swagger.v3.oas.annotations.Parameters;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.*;



import jakarta.annotation.Resource;

import java.util.List;



/**

 * <p>

 * 机构下属服务人员 前端控制器

 * </p>

 *

 * @author itxinfei（心飞为你飞）

 * @since 2023-07-18

 */

@RestController("agencyInstitutionStaffController")

@RequestMapping("/agency/institution-staff")

@Tag(name = "机构端 - 机构下属服务人员相关接口")

public class InstitutionStaffController {

    @Resource

    private IInstitutionStaffService institutionStaffService;



    @PostMapping

    @Operation(summary = "新增机构下属服务人员")

    public void add(@RequestBody InstitutionStaffUpsertReqDTO institutionStaffUpsertReqDTO) {

        institutionStaffService.add(institutionStaffUpsertReqDTO);

    }



    @PutMapping("/{id}")

    @Operation(summary = "更新机构下属服务人员")

    @Parameters({@Parameter(name = "id", description = "机构下属服务人员id", required = true)})

    public void update(@PathVariable("id") Long id, @RequestBody InstitutionStaffUpsertReqDTO institutionStaffUpsertReqDTO) {

        institutionStaffService.update(id, institutionStaffUpsertReqDTO);

    }



    @DeleteMapping("/{id}")

    @Operation(summary = "根据id删除")

    @Parameters({@Parameter(name = "id", description = "机构下属服务人员id", required = true)})

    public void delete(@PathVariable("id") Long id) {

        institutionStaffService.delete(id);

    }



    @GetMapping("/page")

    @Operation(summary = "分页查询")

    public PageResult<InstitutionStaffResDTO> page(InstitutionStaffPageQueryReqDTO institutionStaffPageQueryReqDTO) {

        institutionStaffPageQueryReqDTO.setInstitutionId(UserContext.currentUserId());

        return institutionStaffService.pageQuery(institutionStaffPageQueryReqDTO);

    }



    @GetMapping("/queryInstitutionStaffList")

    @Operation(summary = "机构下属服务人员列表")

    public List<InstitutionStaffSimpleResDTO> queryInstitutionStaffList() {

        return institutionStaffService.queryInstitutionStaffList();

    }

}

