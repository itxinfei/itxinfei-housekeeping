package com.itxinfei.housekeeping.api.customer.dto;



import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Data;



import java.time.LocalDateTime;



@Data

public class InstitutionUserPageDTO {

    @Schema(description = "机构用户id")

    private Long id;

    @Schema(description = "账号")

    private String username;

    @Schema(description = "姓名")

    private String name;

    @Schema(description = "手机号")

    private String phone;

    @Schema(description = "上次活跃时间")

    private LocalDateTime lastLoginTime;

    @Schema(description = "账号状态")

    private Integer status;

    @Schema(description = "认证状态")

    private Integer authStatus;

}

