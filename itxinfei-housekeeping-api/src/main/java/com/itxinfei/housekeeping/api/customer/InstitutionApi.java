package com.itxinfei.housekeeping.api.customer;

import com.itxinfei.housekeeping.api.customer.dto.InstitutionUserPageQueryDTO;
import com.itxinfei.housekeeping.common.model.PageResult;
import com.itxinfei.housekeeping.api.customer.dto.InstitutionUserPageDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.cloud.openfeign.SpringQueryMap;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 机构相关列表
 */
@FeignClient(contextId = "itxinfei-housekeeping-customer", value = "itxinfei-housekeeping-customer", path = "/customer/inner/institutions/user")
public interface InstitutionApi {

    /**
     * 分页查询机构用户信息
     *
     * @param institutionUserPageQueryDTO 查询条件
     * @return
     */
    @GetMapping("")
    PageResult<InstitutionUserPageDTO> queryForAdmin(@SpringQueryMap InstitutionUserPageQueryDTO institutionUserPageQueryDTO);
}
