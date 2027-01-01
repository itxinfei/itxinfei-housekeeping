package com.itxinfei.housekeeping.customer.model.dto.response;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.AllArgsConstructor;

import lombok.Data;

import lombok.NoArgsConstructor;



/**

 * 布尔值响应

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/9/22 21:40

 **/

@Data

@NoArgsConstructor

@AllArgsConstructor

@Schema(description = "布尔值响应")

public class BooleanResDTO {



    /**

     * 是否成功

     */

    @Schema(description = "是否成功")

    private Boolean isSuccess = false;

}

