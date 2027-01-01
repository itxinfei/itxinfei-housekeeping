package com.itxinfei.housekeeping.foundations.model.dto;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



/**

 * @author itxinfei（心飞为你飞）

 */

@Data

@Schema(description = "运营人员新增模型")

public class OperatorAddDTO {

    @Schema(description = "账号")

    private String username;



    @Schema(description = "运营人员姓名")

    private String name;



    @Schema(description = "密码")

    private String password;

}

