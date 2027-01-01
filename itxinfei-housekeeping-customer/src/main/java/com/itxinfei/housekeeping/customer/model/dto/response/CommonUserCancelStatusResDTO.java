package com.itxinfei.housekeeping.customer.model.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * 账号注销申请状态（CU-AUTH-002）
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@Accessors(chain = true)
@Schema(description = "账号注销申请状态")
public class CommonUserCancelStatusResDTO {

    @Schema(description = "状态：0冷静期中，1已注销，2已撤销，null 无申请记录")
    private Integer status;

    @Schema(description = "预计执行时间")
    private LocalDateTime executeTime;
}
