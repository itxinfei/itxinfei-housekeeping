package com.itxinfei.housekeeping.customer.model.dto.response;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.AllArgsConstructor;

import lombok.Data;

import lombok.NoArgsConstructor;



@Data

@NoArgsConstructor

@AllArgsConstructor

@Schema(description = "评价系统token信息")

public class EvaluationTokenDto {



    /**

     * 评价系统token

     */

    @Schema(description = "评价系统token")

    private String token;

}