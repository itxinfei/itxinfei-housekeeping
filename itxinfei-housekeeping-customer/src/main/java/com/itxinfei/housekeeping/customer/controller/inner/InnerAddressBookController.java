package com.itxinfei.housekeeping.customer.controller.inner;



import cn.hutool.core.bean.BeanUtil;

import com.itxinfei.housekeeping.api.customer.AddressBookApi;

import com.itxinfei.housekeeping.api.customer.dto.response.AddressBookResDTO;

import com.itxinfei.housekeeping.customer.model.domain.AddressBook;

import com.itxinfei.housekeeping.customer.service.IAddressBookService;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Parameter;

import io.swagger.v3.oas.annotations.Parameters;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.web.bind.annotation.PathVariable;

import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RestController;



import jakarta.annotation.Resource;



/**

 * 内部接口 - 地址薄相关接口

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/7/10 09:21

 **/

@RestController

@RequestMapping("/inner/address-book")

@Tag(name = "内部接口 - 地址薄相关接口")

public class InnerAddressBookController implements AddressBookApi {

    @Resource

    private IAddressBookService addressBookService;



    @Override

    @GetMapping("/{id}")

    @Operation(summary = "地址薄详情")

    @Parameters({@Parameter(name = "id", description = "地址薄id", required = true)})

    public AddressBookResDTO detail(@PathVariable("id") Long id) {

        AddressBook addressBook = addressBookService.getById(id);

        return BeanUtil.toBean(addressBook, AddressBookResDTO.class);

    }



}