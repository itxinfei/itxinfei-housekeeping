package com.itxinfei.housekeeping.api.customer;

import com.itxinfei.housekeeping.api.customer.dto.request.CommonUserPageQueryReqDTO;
import com.itxinfei.housekeeping.api.customer.dto.request.CommonUserUpdateReqDTO;
import com.itxinfei.housekeeping.api.customer.dto.response.CommonUserResDTO;
import com.itxinfei.housekeeping.common.model.PageResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.cloud.openfeign.SpringQueryMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 内部接口 - 普通用户相关接口
 *
 * @author itxinfei（心飞为你飞）
 */
@FeignClient(contextId = "itxinfei-housekeeping-customer", value = "itxinfei-housekeeping-customer", path = "/customer/inner/common-user")
public interface CommonUserApi {

    @GetMapping("/{id}")
    CommonUserResDTO findById(@PathVariable("id") Long id);
}
