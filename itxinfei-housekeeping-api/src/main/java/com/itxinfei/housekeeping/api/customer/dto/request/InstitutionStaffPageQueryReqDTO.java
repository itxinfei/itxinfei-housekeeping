package com.itxinfei.housekeeping.api.customer.dto.request;



import com.itxinfei.housekeeping.common.model.dto.PageQueryDTO;

import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



/**

 * 机构下属服务人员分页查询

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/7/18 20:42

 **/

@Data

@Schema(description = "机构下属服务人员分页查询请求")

public class InstitutionStaffPageQueryReqDTO extends PageQueryDTO {

    /**

     * 机构id

     */

    @Schema(description = "机构id")

    private Long institutionId;



    /**

     * 姓名

     */

    @Schema(description = "姓名")

    private String name;



    /**

     * 手机号

     */

    @Schema(description = "手机号")

    private String phone;

}

