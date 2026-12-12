package com.itxinfei.housekeeping.api.customer.dto.request;



import com.itxinfei.housekeeping.common.model.dto.PageQueryDTO;

import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



@Data

@Schema(description = "用户分页查询请求")

public class CommonUserPageQueryReqDTO extends PageQueryDTO {

    /**

     * 昵称

     */

    @Schema(description = "昵称")

    private String nickname;



    /**

     * 电话

     */

    @Schema(description = "电话")

    private String phone;

}