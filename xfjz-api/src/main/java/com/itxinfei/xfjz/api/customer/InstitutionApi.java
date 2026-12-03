package com.itxinfei.xfjz.api.customer;

import com.itxinfei.xfjz.api.customer.dto.InstitutionUserPageQueryDTO;
import com.itxinfei.xfjz.common.model.PageResult;
import com.itxinfei.xfjz.api.customer.dto.InstitutionUserPageDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.cloud.openfeign.SpringQueryMap;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 机构相关列表
 */
@FeignClient(contextId = "xfjz-customer", value = "xfjz-customer", path = "/customer/inner/institutions/user")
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
