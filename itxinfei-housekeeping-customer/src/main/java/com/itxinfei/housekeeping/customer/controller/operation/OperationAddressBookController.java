package com.itxinfei.housekeeping.customer.controller.operation;

import com.itxinfei.housekeeping.api.customer.dto.response.AddressBookResDTO;
import com.itxinfei.housekeeping.customer.service.IAddressBookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * 运营端 - 地址簿接口
 * <p>
 * 目前只服务于运营代客下单：按客户 id 查出该客户名下全部服务地址供运营选择。
 *
 * @author itxinfei（心飞为你飞）
 */
@RestController("operationAddressBookController")
@RequestMapping("/operation/address-book")
@Tag(name = "运营端 - 地址簿")
public class OperationAddressBookController {

    @Resource
    private IAddressBookService addressBookService;

    @GetMapping("/by-user")
    @Operation(summary = "按客户查地址列表（代客下单选择服务地址）")
    @Parameters({@Parameter(name = "userId", description = "客户id", required = true)})
    public List<AddressBookResDTO> byUser(@RequestParam("userId") Long userId) {
        return addressBookService.listByUserId(userId);
    }
}
