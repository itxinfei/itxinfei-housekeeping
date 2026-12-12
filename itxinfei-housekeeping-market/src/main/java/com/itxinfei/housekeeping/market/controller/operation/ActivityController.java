package com.itxinfei.housekeeping.market.controller.operation;



import com.itxinfei.housekeeping.common.model.PageResult;

import com.itxinfei.housekeeping.market.model.dto.request.ActivityQueryForPageReqDTO;

import com.itxinfei.housekeeping.market.model.dto.request.ActivitySaveReqDTO;

import com.itxinfei.housekeeping.market.model.dto.response.ActivityInfoResDTO;

import com.itxinfei.housekeeping.market.service.IActivityService;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Parameter;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.validation.annotation.Validated;

import org.springframework.web.bind.annotation.*;



import jakarta.annotation.Resource;



@RestController("operationActivityController")

@RequestMapping("/operation/activity")

@Tag(name = "运营端-活动相关接口")

public class ActivityController {



    @Resource

    private IActivityService activityService;



    @GetMapping("/page")

    @Operation(summary = "运营端分页查询活动")

    public PageResult<ActivityInfoResDTO> queryForPage(ActivityQueryForPageReqDTO activityQueryForPageReqDTO) {

        return activityService.queryForPage(activityQueryForPageReqDTO);

    }



    @GetMapping("/{id}")

    @Operation(summary = "查询活动详情")

    @Parameter(name = "id", description = "活动id", required = true)

    public ActivityInfoResDTO getDetail(@PathVariable("id") Long id) {

        return activityService.queryById(id);

    }



    @PostMapping("/save")

    @Operation(summary = "活动保存")

    public void save(@Validated @RequestBody ActivitySaveReqDTO activitySaveReqDTO) {

        activityService.save(activitySaveReqDTO);

    }



    @PostMapping("/revoke/{id}")

    @Operation(summary = "活动撤销")

    @Parameter(name = "id", description = "活动id", required = true)

    public void revoke(@PathVariable("id") Long id) {

        activityService.revoke(id);

    }



}

