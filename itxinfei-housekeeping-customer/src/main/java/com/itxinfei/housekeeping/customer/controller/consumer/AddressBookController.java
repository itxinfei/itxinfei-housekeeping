package com.itxinfei.housekeeping.customer.controller.consumer;





import com.itxinfei.housekeeping.api.customer.dto.response.AddressBookResDTO;
import com.itxinfei.housekeeping.common.annotation.Idempotent;
import com.itxinfei.housekeeping.common.model.PageResult;

import com.itxinfei.housekeeping.customer.model.dto.request.AddressBookPageQueryReqDTO;

import com.itxinfei.housekeeping.customer.model.dto.request.AddressBookUpsertReqDTO;

import com.itxinfei.housekeeping.customer.service.IAddressBookService;

import com.itxinfei.housekeeping.mvc.utils.UserContext;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Parameter;

import io.swagger.v3.oas.annotations.Parameters;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.*;



import jakarta.annotation.Resource;

import jakarta.validation.constraints.NotNull;

import java.util.List;



/**

 * <p>

 * 地址薄 前端控制器

 * </p>

 *

 * @author itxinfei（心飞为你飞）

 * @since 2023-07-06

 */

@RestController("consumerAddressBookController")

@RequestMapping("/consumer/address-book")

@Tag(name = "用户端 - 地址薄相关接口")

public class AddressBookController {

    @Resource

    private IAddressBookService addressBookService;



    @PostMapping

    @Operation(summary = "地址薄新增")

    public void add(@RequestBody AddressBookUpsertReqDTO addressBookUpsertReqDTO) {

        addressBookService.add(addressBookUpsertReqDTO);

    }



    @PutMapping("/{id}")

    @Operation(summary = "地址薄修改")

    @Parameters({@Parameter(name = "id", description = "地址薄id", required = true)})

    public void update(@NotNull(message = "id不能为空") @PathVariable("id") Long id,

                       @RequestBody AddressBookUpsertReqDTO addressBookUpsertReqDTO) {

        addressBookService.update(id, addressBookUpsertReqDTO);

    }



    @GetMapping("/{id}")

    @Operation(summary = "地址薄详情")

    @Parameters({@Parameter(name = "id", description = "地址薄id", required = true)})

    public AddressBookResDTO detail(@NotNull(message = "id不能为空") @PathVariable("id") Long id) {

        return addressBookService.getOwnedDetail(id);

    }



    @PutMapping("/default")

    @Operation(summary = "地址薄设为默认/取消默认")

    @Parameters({@Parameter(name = "id", description = "地址薄id", required = true), @Parameter(name = "flag", description = "是否为默认地址，0：否，1：是", required = true)})

    @Idempotent(keySpel = "#{id}:#{flag}", expireSeconds = 60, message = "默认地址设置处理中，请勿重复点击")

    public void updateDefaultStatus(@NotNull(message = "id不能为空") @RequestParam("id") Long id,

                                    @NotNull(message = "状态值不能为空") @RequestParam("flag") Integer flag) {

        addressBookService.updateDefaultStatus(UserContext.currentUserId(), id, flag);

    }



    @DeleteMapping("/batch")

    @Operation(summary = "地址薄批量删除")

    @Parameter(name = "ids", description = "地址薄id列表", required = true)

    public void logicallyDelete(@NotNull(message = "id列表不能为空") @RequestBody List<Long> ids) {

        addressBookService.removeOwnedByIds(ids);

    }



    @GetMapping("/page")

    @Operation(summary = "地址薄分页查询")

    public PageResult<AddressBookResDTO> page(AddressBookPageQueryReqDTO addressBookPageQueryReqDTO) {

        return addressBookService.page(addressBookPageQueryReqDTO);

    }



    @GetMapping("/defaultAddress")

    @Operation(summary = "获取默认地址")

    public AddressBookResDTO defaultAddress() {

        return addressBookService.defaultAddress();

    }

}

