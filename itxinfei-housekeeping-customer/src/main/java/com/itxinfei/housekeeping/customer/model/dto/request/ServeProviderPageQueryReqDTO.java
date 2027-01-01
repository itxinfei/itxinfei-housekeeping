package com.itxinfei.housekeeping.customer.model.dto.request;



import com.itxinfei.housekeeping.common.model.dto.PageQueryDTO;

import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



/**

 * <p>

 * 服务人员/机构分页查询请求

 * </p>

 *

 * @author itxinfei（心飞为你飞）

 * @since 2023-07-06

 */

@Data

@Schema(description = "服务人员/机构分页查询请求")

public class ServeProviderPageQueryReqDTO extends PageQueryDTO {



    /**

     * 名称

     */

    @Schema(description = "名称")

    private String name;



    /**

     * 手机号

     */

    @Schema(description = "手机号")

    private String phone;



    /**

     * 是否可以接单，0：关闭接单，1：开启接单

     */

    @Schema(description = "是否可以接单，0：关闭接单，1：开启接单")

    private Integer canPickUp;



    /**

     * 状态，0：正常，1：冻结

     */

    @Schema(description = "状态，0：正常，1：冻结")

    private Integer status;

}

