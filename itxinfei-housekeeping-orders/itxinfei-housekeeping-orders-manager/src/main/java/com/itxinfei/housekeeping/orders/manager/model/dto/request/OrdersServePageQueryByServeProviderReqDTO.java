package com.itxinfei.housekeeping.orders.manager.model.dto.request;



import com.itxinfei.housekeeping.common.model.dto.PageQueryDTO;

import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



/**

 * 根据服务人员/机构分页查询服务数据

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/9/15 18:55

 **/

@Data

@Schema(description = "根据服务人员/机构分页查询服务单相关模型")

public class OrdersServePageQueryByServeProviderReqDTO extends PageQueryDTO {

    /**

     * 用户类型，2：服务人员，3：机构

     */

    @Schema(description = "用户类型，2：服务人员，3：机构")

    private Integer userType;



    /**

     * 服务人员/机构id

     */

    @Schema(description = "服务人员/机构id")

    private Long serveProviderId;

}

