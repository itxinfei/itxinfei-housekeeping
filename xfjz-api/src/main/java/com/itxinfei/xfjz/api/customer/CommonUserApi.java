package com.itxinfei.xfjz.api.customer;

import com.itxinfei.xfjz.api.customer.dto.request.CommonUserPageQueryReqDTO;
import com.itxinfei.xfjz.api.customer.dto.request.CommonUserUpdateReqDTO;
import com.itxinfei.xfjz.api.customer.dto.response.CommonUserResDTO;
import com.itxinfei.xfjz.common.model.PageResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.cloud.openfeign.SpringQueryMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 内部接口 - 普通用户相关接口
 *
 * @author itxinfei
 */
@FeignClient(contextId = "xfjz-customer", value = "xfjz-customer", path = "/customer/inner/common-user")
public interface CommonUserApi {

    @GetMapping("/{id}")
    CommonUserResDTO findById(@PathVariable("id") Long id);
}
