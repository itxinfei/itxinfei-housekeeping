package com.itxinfei.housekeeping.customer.controller.inner;



import com.itxinfei.housekeeping.api.customer.CommonUserApi;

import com.itxinfei.housekeeping.api.customer.dto.response.CommonUserResDTO;

import com.itxinfei.housekeeping.common.utils.BeanUtils;

import com.itxinfei.housekeeping.customer.service.ICommonUserService;

import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RestController;



import jakarta.annotation.Resource;



/**

 * 内部接口-普通用户相关接口

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/7/7 19:34

 **/

@RestController

@RequestMapping("/inner/common-user")

@Tag(name = "内部接口 - 普通用户相关接口")

public class InnerCommonUserController implements CommonUserApi {

    @Resource

    private ICommonUserService commonUserService;



    @Override

    public CommonUserResDTO findById(Long id) {

        return BeanUtils.toBean(commonUserService.getById(id), CommonUserResDTO.class);

    }

}

