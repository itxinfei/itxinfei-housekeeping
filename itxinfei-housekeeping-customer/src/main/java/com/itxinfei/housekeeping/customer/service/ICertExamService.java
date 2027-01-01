package com.itxinfei.housekeeping.customer.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.itxinfei.housekeeping.customer.model.domain.CertExam;
import com.itxinfei.housekeeping.customer.model.domain.CertExamRecord;
import com.itxinfei.housekeeping.customer.model.dto.request.CertExamSubmitReqDTO;
import com.itxinfei.housekeeping.customer.model.dto.response.CertAccessStatusResDTO;
import com.itxinfei.housekeeping.customer.model.dto.response.CertExamResDTO;
import com.itxinfei.housekeeping.customer.model.dto.response.CertExamSubmitResDTO;

import java.util.List;

/**
 * 准入考试服务（S4-B1 地基，B3 交卷/三关校验补全）。
 *
 * @author itxinfei（心飞为你飞）
 */
public interface ICertExamService extends IService<CertExam> {

    /**
     * 按考试类型 + 服务类型查启用考卷。
     *
     * @param examType     考试类型
     * @param serveTypeId  服务类型id（SOP 考试用，可空）
     * @return 启用考卷列表
     */
    List<CertExam> listActiveExams(Integer examType, Long serveTypeId);

    /**
     * 保存考试记录。
     *
     * @param record 考试记录
     */
    void saveRecord(CertExamRecord record);

    /**
     * 查某主体某考卷的历史记录。
     *
     * @param providerId 主体id
     * @param examId     考卷id
     * @return 记录列表（按时间正序）
     */
    List<CertExamRecord> listRecords(Long providerId, Long examId);

    /**
     * 我可参加的考试及被拦截/未配置原因（三关顺序校验，S4-B3）。
     *
     * @param providerId 主体id
     * @return 考试项列表
     */
    List<CertExamResDTO> listMyExams(Long providerId);

    /**
     * 交卷判分：客观题自动判分，落考试记录；通过后回写培训合格材料（cert_type=5）。
     *
     * @param providerId 主体id
     * @param examId     考卷id
     * @param req        答题
     * @return 分数与是否通过
     */
    CertExamSubmitResDTO submit(Long providerId, Long examId, CertExamSubmitReqDTO req);

    /**
     * 准入状态总览：材料 + 考试综合判定。
     *
     * @param providerId 主体id
     * @return 准入状态
     */
    CertAccessStatusResDTO accessStatus(Long providerId);
}
