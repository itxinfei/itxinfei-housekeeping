package com.itxinfei.housekeeping.market.service;

import com.itxinfei.housekeeping.api.market.dto.request.PassApplyReqDTO;
import com.itxinfei.housekeeping.api.market.dto.response.PassApplyResDTO;
import com.itxinfei.housekeeping.api.market.dto.response.PassUserResDTO;
import com.itxinfei.housekeeping.common.model.PageResult;
import com.itxinfei.housekeeping.market.model.domain.PassTemplate;
import com.itxinfei.housekeeping.market.model.dto.request.PassUserPageQueryReqDTO;
import com.itxinfei.housekeeping.market.model.dto.response.PassUserLedgerResDTO;
import com.itxinfei.housekeeping.market.model.dto.response.PassWriteOffResDTO;

import java.math.BigDecimal;
import java.util.List;

/**
 * <p>
 * 次卡/权益包服务（MK-CARD-001）
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-24
 */
public interface IPassService {

    /**
     * 查询用户可用次卡（状态可用且未过期且有剩余次数）
     *
     * @param userId 用户id
     * @return 次卡列表
     */
    List<PassUserResDTO> listByUser(Long userId);

    /**
     * 下单核销：扣减一次并返回抵扣金额
     *
     * @param reqDTO 核销请求
     * @return 核销结果（折扣额 + 免上门费额）
     */
    PassApplyResDTO apply(PassApplyReqDTO reqDTO);

    /**
     * 按订单回退核销（取消订单时调用）
     *
     * @param ordersId 订单id
     */
    void backByOrdersId(Long ordersId);

    /**
     * 运营发放次卡给用户
     *
     * @param userId     用户id
     * @param templateId 模板id
     */
    void grant(Long userId, Long templateId);

    /**
     * 全部启用中的模板列表
     *
     * @return 模板列表
     */
    List<PassTemplate> listTemplates();

    /**
     * 新增模板
     *
     * @param template 模板
     */
    void addTemplate(PassTemplate template);

    /**
     * 删除模板（逻辑删除）
     *
     * @param id 模板id
     */
    void removeTemplate(Long id);

    /**
     * 运营台账分页：按用户持有的次卡查询额度使用情况（S3-A5）
     *
     * @param reqDTO 查询条件（userId / templateId / status 均可选）
     * @return 分页台账
     */
    PageResult<PassUserLedgerResDTO> ledgerPage(PassUserPageQueryReqDTO reqDTO);

    /**
     * 某张次卡的核销/回退流水（S3-A5）
     *
     * @param passUserId 用户次卡id
     * @return 流水列表，按时间倒序
     */
    List<PassWriteOffResDTO> listWriteOffs(Long passUserId);
}
