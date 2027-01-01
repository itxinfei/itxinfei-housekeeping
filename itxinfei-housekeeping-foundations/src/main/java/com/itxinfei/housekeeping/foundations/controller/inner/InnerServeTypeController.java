package com.itxinfei.housekeeping.foundations.controller.inner;





import cn.hutool.core.bean.BeanUtil;

import com.itxinfei.housekeeping.api.foundations.ServeTypeApi;

import com.itxinfei.housekeeping.api.foundations.dto.response.ServeTypeSimpleResDTO;

import com.itxinfei.housekeeping.foundations.enums.FoundationStatusEnum;

import com.itxinfei.housekeeping.foundations.service.IServeTypeService;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.web.bind.annotation.RestController;



import jakarta.annotation.Resource;

import java.util.List;



/**

 * <p>

 * 内部接口 - 服务类型相关接口

 * </p>

 *

 * @author itxinfei（心飞为你飞）

 * @since 2023-07-03

 */

@RestController

@RequestMapping("/inner/serve-type")

@Tag(name = "内部接口 - 服务类型相关接口")

public class InnerServeTypeController implements ServeTypeApi {

    @Resource

    private IServeTypeService serveTypeService;



    @Override

    @GetMapping("/listByIds")

    @Operation(summary = "根据id列表查询服务类型")

    public List<ServeTypeSimpleResDTO> listByIds(@RequestParam("ids") List<Long> ids) {

        return BeanUtil.copyToList(serveTypeService.listByIds(ids), ServeTypeSimpleResDTO.class);

    }

}

