package com.itxinfei.housekeeping.foundations.model.dto.response;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.AllArgsConstructor;

import lombok.Data;

import lombok.NoArgsConstructor;



@Data

@Schema(description = "登录结果")

@NoArgsConstructor

@AllArgsConstructor

public class LoginResDTO {



    @Schema(description = "运营端访问token")

    private String token;

}

