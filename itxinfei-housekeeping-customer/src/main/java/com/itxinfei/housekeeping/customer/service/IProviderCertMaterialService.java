package com.itxinfei.housekeeping.customer.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.itxinfei.housekeeping.customer.model.domain.ProviderCertMaterial;

import java.time.LocalDate;
import java.util.List;

/**
 * 准入材料服务（S4-B1）。
 *
 * @author itxinfei（心飞为你飞）
 */
public interface IProviderCertMaterialService extends IService<ProviderCertMaterial> {

    /**
     * 按主体与材料类型查最新材料。
     *
     * @param providerId   主体id
     * @param certType     材料类型，可空
     * @return 材料列表
     */
    List<ProviderCertMaterial> listByProvider(Long providerId, Integer certType);

    /**
     * 运营审核材料：通过/驳回，写审核人/时间/驳回原因。
     *
     * @param id           材料id
     * @param approved     true 通过 / false 驳回
     * @param rejectReason 驳回原因（驳回时必填）
     * @param operator     审核人
     */
    void verify(Long id, boolean approved, String rejectReason, String operator);

    /**
     * 查即将到期/已过期的通过材料（供提醒与停单扫描）。
     *
     * @param remindBeforeDays 到期前提醒天数
     * @param today            基准日期
     * @return 材料列表（仅 verify_status=1 且 expire_at 非空）
     */
    List<ProviderCertMaterial> listExpiring(int remindBeforeDays, LocalDate today);

    /**
     * 准入能力判定：材料被驳回 / 已过期 → 不可抢单；即将到期仅提醒不拦截。
     * 能力级判定，不修改账号冻结状态（施工单 §8.2）。
     *
     * @param providerId 主体id
     * @param today      基准日期
     * @return 判定结果（canSeize + 阻断原因，可抢单时原因为空）
     */
    CertAccessDecision decideAccess(Long providerId, LocalDate today);

    /**
     * 准入判定结果。
     */
    class CertAccessDecision {
        /**
         * 是否可抢单
         */
        private final boolean canSeize;
        /**
         * 阻断原因（可抢单为空）
         */
        private final String blockReason;

        public CertAccessDecision(boolean canSeize, String blockReason) {
            this.canSeize = canSeize;
            this.blockReason = blockReason;
        }

        public boolean isCanSeize() {
            return canSeize;
        }

        public String getBlockReason() {
            return blockReason;
        }
    }
}
