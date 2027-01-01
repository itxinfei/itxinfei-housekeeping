package com.itxinfei.housekeeping.trade.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itxinfei.housekeeping.common.model.PageResult;
import com.itxinfei.housekeeping.common.model.dto.PageQueryDTO;
import com.itxinfei.housekeeping.trade.model.domain.Settlement;
import com.itxinfei.housekeeping.trade.model.dto.request.SettlementAdjustReqDTO;
import com.itxinfei.housekeeping.trade.model.dto.request.SettlementDisputeReqDTO;
import com.itxinfei.housekeeping.trade.model.dto.request.SettlementPayReqDTO;
import com.itxinfei.housekeeping.trade.model.dto.response.SettlementDetailResDTO;
import com.itxinfei.housekeeping.trade.model.dto.response.SettlementResDTO;

import java.util.List;

/**
 * 结算生成与确认服务（Sprint4 S4-A3 / S4-A4，GAP-SET-001）。
 *
 * <p>A3 按周期扫描已完成且过售后期的服务单，按主体聚合生成结算单与明细；
 * A4 提供机构/个体/运营三端的列表、详情、确认、异议、打款登记、人工调整、归档链路。
 * 本期"做账不做钱"：不做自动代付/提现，打款为线下凭证登记。</p>
 *
 * @author itxinfei（心飞为你飞）
 */
public interface SettlementService {

    /**
     * 生成本期结算单。
     *
     * @return 本次新生成的结算单数量
     */
    int generateSettlements();

    /**
     * 批量回写服务单为已结算（出单成功后的闭环，失败仅告警不回滚出单）。
     *
     * @param serveIds 已出单的服务单 id 列表
     */
    void markSettled(List<Long> serveIds);

    /**
     * 机构/个体端：按登录主体分页查结算单。
     *
     * @param query      分页条件
     * @param subjectId  主体 id（取自登录主体）
     * @param subjectType 主体类型（2 个体 / 3 机构）
     * @return 结算单分页
     */
    PageResult<SettlementResDTO> pageSubjectSettlements(PageQueryDTO query, Long subjectId, Integer subjectType);

    /**
     * 运营端：全量分页查结算单，可按状态/主体类型筛选。
     *
     * @param query     分页条件
     * @param status    状态（可空）
     * @param subjectType 主体类型（可空）
     * @return 结算单分页
     */
    PageResult<SettlementResDTO> pageOperationSettlements(PageQueryDTO query, Integer status, Integer subjectType);

    /**
     * 结算单详情（表头 + 明细）。
     *
     * @param id          结算单 id
     * @param subjectId  主体 id（取自登录主体，运营传 null 跳过归属校验）
     * @param subjectType 主体类型（取自登录主体，运营传 null 跳过归属校验）
     * @return 详情
     */
    SettlementDetailResDTO detail(Long id, Long subjectId, Integer subjectType);

    /**
     * 主体确认结算单：待确认/有异议 → 已确认；确认后金额不可再改。
     *
     * @param id          结算单 id
     * @param subjectId   当前登录主体 id
     * @param subjectType 当前登录主体类型
     * @param operator    操作人标识
     */
    void confirm(Long id, Long subjectId, Integer subjectType, String operator);

    /**
     * 主体提异议：待确认 → 有异议；必填原因且至少一条争议明细。
     *
     * @param id          结算单 id
     * @param subjectId   当前登录主体 id
     * @param subjectType 当前登录主体类型
     * @param req         异议请求
     */
    void dispute(Long id, Long subjectId, Integer subjectType, SettlementDisputeReqDTO req);

    /**
     * 运营打款登记：已确认 → 已打款；三必填 + 金额等于净额 + 凭证号去重。
     *
     * @param id  结算单 id
     * @param req 打款请求
     */
    void registerPay(Long id, SettlementPayReqDTO req);

    /**
     * 运营人工调整：待确认/有异议单生成调整明细并回写净额；已确认及之后不可改金额。
     *
     * @param id  结算单 id
     * @param req 调整请求
     */
    void adjust(Long id, SettlementAdjustReqDTO req);

    /**
     * 运营归档：已打款 → 已归档。
     *
     * @param id 结算单 id
     */
    void archive(Long id);

    /**
     * 运营处理异议：认错则经人工调整后回到待确认；不认则写异议回复。
     *
     * @param id       结算单 id
     * @param reply    处理结论/回复（必填）
     * @param accepted 是否认可异议（true 回待确认，false 维持有异议并记录回复）
     */
    void resolveDispute(Long id, String reply, boolean accepted);

    /**
     * 内部：按 id 查结算单（供校验/扩展用）。
     *
     * @param id 结算单 id
     * @return 结算单实体
     */
    Settlement getRequired(Long id);

    /**
     * 登记一笔已结算后的退款扣回（S4-A5）。
     *
     * <p>仅当订单已进入历史结算单（状态 3/4/5）才登记；未出单的退款由出单环节直接排除，不进本表。
     * 同一订单重复退款幂等：已存在待扣回/已扣回记录则跳过。</p>
     *
     * @param orderId  订单 id
     * @param refundNo 退款单号
     */
    void registerSettledRefund(Long orderId, Long refundNo);

    /**
     * 把待扣回登记聚合成下期结算单的退款扣回明细（S4-A5），由结算生成 Job 调用。
     *
     * <p>已出单（3/4/5）不回头改原单；扣回额取原结算明细 net，生成 {@code item_type=2} 负项。</p>
     */
    void applyPendingRefundDeductions();
}
