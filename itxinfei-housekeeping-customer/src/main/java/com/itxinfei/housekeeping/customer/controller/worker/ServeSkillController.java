package com.itxinfei.housekeeping.customer.controller.worker;





import com.itxinfei.housekeeping.api.foundations.dto.response.ServeItemSimpleResDTO;

import com.itxinfei.housekeeping.api.foundations.dto.response.ServeTypeSimpleResDTO;

import com.itxinfei.housekeeping.customer.model.dto.request.ServeSkillAddReqDTO;

import com.itxinfei.housekeeping.customer.model.dto.response.ServeSkillCategoryResDTO;

import com.itxinfei.housekeeping.customer.service.IServeSkillService;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.*;



import jakarta.annotation.Resource;

import java.util.List;



/**

 * <p>

 * 服务技能表 前端控制器

 * </p>

 *

 * @author itxinfei（心飞为你飞）

 * @since 2023-07-18

 */

@RestController("workerServeSkillController")

@RequestMapping("/worker/serve-skill")

@Tag(name = "服务端 - 服务技能相关接口")

public class ServeSkillController {

    @Resource

    private IServeSkillService serveSkillService;



    @PostMapping("/batchUpsert")

    @Operation(summary = "批量新增或修改服务技能")

    public void listServeType(@RequestBody List<ServeSkillAddReqDTO> serveSkillAddReqDTOList) {

        serveSkillService.batchUpsert(serveSkillAddReqDTOList);

    }



    @GetMapping("/category")

    @Operation(summary = "查询服务技能目录")

    public List<ServeSkillCategoryResDTO> category() {

        return serveSkillService.category();

    }



    @GetMapping("/queryCurrentUserServeSkillTypeList")

    @Operation(summary = "查询当前用户的服务技能类型")

    public List<ServeTypeSimpleResDTO> queryCurrentUserServeSkillTypeList() {

        return serveSkillService.queryCurrentUserServeSkillTypeList();

    }



    @GetMapping("/queryCurrentUserServeSkillItemList")

    @Operation(summary = "查询当前用户的服务技能")

    public List<ServeItemSimpleResDTO> queryCurrentUserServeSkillItemList() {

        return serveSkillService.queryCurrentUserServeSkillItemList();

    }

}

