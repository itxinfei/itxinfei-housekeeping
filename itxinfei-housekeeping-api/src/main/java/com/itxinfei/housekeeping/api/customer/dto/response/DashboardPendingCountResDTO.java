package com.itxinfei.housekeeping.api.customer.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 运营看板 - customer 域待办计数（待审核认证 + 差评待处理）。
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardPendingCountResDTO {

    /**
     * 待审核认证数量（服务人员 + 机构认证中 certification_status=1）
     */
    private Long pendingCertCount;

    /**
     * 差评待处理数量（score_level=1、未删除、审核通过、运营尚未回复跟进）
     */
    private Long badReviewPendingCount;
}
