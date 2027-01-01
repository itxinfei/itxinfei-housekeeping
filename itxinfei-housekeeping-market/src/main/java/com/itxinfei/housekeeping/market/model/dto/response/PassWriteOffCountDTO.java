package com.itxinfei.housekeeping.market.model.dto.response;

import lombok.Data;

/**
 * <p>
 * 按用户次卡分组的核销条数（S3-A5 台账异常校验用）
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-26
 */
@Data
public class PassWriteOffCountDTO {

    /**
     * 用户次卡id
     */
    private Long passUserId;

    /**
     * 未回退的核销条数
     */
    private Long cnt;

}
