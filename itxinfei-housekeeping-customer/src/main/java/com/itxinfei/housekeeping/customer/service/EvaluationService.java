package com.itxinfei.housekeeping.customer.service;

import com.itxinfei.housekeeping.api.customer.dto.request.EvaluationSubmitReqDTO;
import com.itxinfei.housekeeping.common.model.CurrentUserInfo;
import com.itxinfei.housekeeping.common.model.PageResult;
import com.itxinfei.housekeeping.customer.model.dto.request.AuditReqDTO;
import com.itxinfei.housekeeping.customer.model.dto.request.EvaluationAppendReqDTO;
import com.itxinfei.housekeeping.customer.model.dto.request.EvaluationAuditReqDTO;
import com.itxinfei.housekeeping.customer.model.dto.request.EvaluationOperationPageReqDTO;
import com.itxinfei.housekeeping.customer.model.dto.request.EvaluationPageByTargetReqDTO;
import com.itxinfei.housekeeping.customer.model.dto.request.EvaluationReplyReqDTO;
import com.itxinfei.housekeeping.customer.model.dto.request.LikeOrCancelReqDTO;
import com.itxinfei.housekeeping.customer.model.dto.request.EvaluationReportPageReqDTO;
import com.itxinfei.housekeeping.customer.model.dto.request.EvaluationReportHandleReqDTO;
import com.itxinfei.housekeeping.customer.model.dto.response.*;

import java.util.List;
import java.util.Map;

/**
 * @author itxinfei（心飞为你飞）
 */
public interface EvaluationService {

    /**
     * 发表评价
     *
     * @param evaluationSubmitReqDTO 发表评价请求体
     */
    BooleanResDTO submit(EvaluationSubmitReqDTO evaluationSubmitReqDTO);

    /**
     * 根据对象属性分页查询评价列表
     *
     * @param evaluationPageByTargetReqDTO 分页查询请求体
     * @return 分页结果
     */
    List<EvaluationResDTO> pageByTarget(EvaluationPageByTargetReqDTO evaluationPageByTargetReqDTO);

    /**
     * 删除评价
     *
     * @param id 评价id
     */
    void delete(String id);

    /**
     * 点赞或取消点赞
     *
     * @param likeOrCancelReqDTO 点赞请求数据
     */
    void likeOrCancel(LikeOrCancelReqDTO likeOrCancelReqDTO);

    /**
     * 用户举报
     *
     * @param auditReqDTO 举报请求
     */
    void userReport(AuditReqDTO auditReqDTO);

    /**
     * 分页查询当前用户评价列表
     *
     * @param pageNo   页码，默认为1
     * @param pageSize 页面大小，默认为10
     * @return 当前用户评价列表
     */
    List<EvaluationAndOrdersResDTO> pageByCurrentUser(Integer pageNo, Integer pageSize);

    /**
     * 根据评价等级分页查询当前用户评价列表
     *
     * @param scoreLevel 评价等级，1差评，2中评，3好评
     * @param pageNo     页码
     * @param pageSize   页面大小
     * @return 评价列表
     */
    List<EvaluationAndOrdersResDTO> pageByCurrentUserAndScoreLevel(Integer scoreLevel, Integer pageNo, Integer pageSize);

    /**
     * 根据订单id列表查询师傅评分
     *
     * @param orderIds 订单id列表
     * @return 评分
     */
    Map<String, Double> queryServeProviderScoreByOrdersId(List<Long> orderIds);

    /**
     * 获取评价系统信息
     *
     * @return 评价系统信息
     */
    EvaluationTokenDto getEvaluationInfo();

    /**
     * 根据对象类型和订单id查询评价
     *
     * @param targetTypeId 对象类型id
     * @param ordersId     订单id
     * @return 评价
     */
    EvaluationResDTO queryByTargetTypeIdAndOrdersId(CurrentUserInfo currentUserInfo, String targetTypeId, Long ordersId);

    /**
     * 查询所有的评价配置信息
     *
     * @return 评价配置信息
     */
    AllEvaluationSystemInfoResDTO findAllSystemInfo(CurrentUserInfo currentUserInfo);

    /**
     * 自动评价
     *
     * @param evaluationSubmitReqDTO 评价信息
     */
    void autoEvaluate(EvaluationSubmitReqDTO evaluationSubmitReqDTO);

    /**
     * 追评（CU-EVL-002）：首评后追评窗口内可追加 1 次，不改首评星级。
     *
     * @param req 追评请求（订单id、追评内容、图片）
     */
    BooleanResDTO append(EvaluationAppendReqDTO req);

    /**
     * 运营端分页查询评价列表（全等级、支持类型/对象/等级/关键词/时间窗）。
     *
     * @param req 运营分页查询请求
     * @return 分页评价列表
     */
    PageResult<EvaluationResDTO> pageOperation(EvaluationOperationPageReqDTO req);

    /**
     * 运营端回复评价。
     *
     * @param req 回复请求（评价id、回复内容）
     */
    void reply(EvaluationReplyReqDTO req);

    /**
     * 运营端删除评价（逻辑删除，放开评价人本人限制）。
     *
     * @param id 评价id
     */
    void deleteByOperation(String id);

    /**
     * 运营端审核评价（GAP-EVL-001 人工队列）：通过/驳回，记录审核人与备注。
     *
     * @param id  评价id
     * @param req 审核请求（结果、备注）
     */
    void audit(String id, EvaluationAuditReqDTO req);

    /**
     * 运营端举报记录分页查询（OP-EVL-002）。
     *
     * @param req 查询入参
     * @return 举报分页
     */
    PageResult<EvaluationReportResDTO> pageReport(EvaluationReportPageReqDTO req);

    /**
     * 运营端处理举报（OP-EVL-002）：隐藏评价/警告用户，或驳回举报，必填处理说明。
     *
     * @param id  举报记录id
     * @param req 处理请求（动作、说明）
     */
    void handleReport(String id, EvaluationReportHandleReqDTO req);
}
