package com.itxinfei.housekeeping.customer.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.itxinfei.housekeeping.common.expcetions.BadRequestException;
import com.itxinfei.housekeeping.common.utils.JsonUtils;
import com.itxinfei.housekeeping.customer.config.CustomerConfigReader;
import com.itxinfei.housekeeping.customer.enums.CertExamTypeEnum;
import com.itxinfei.housekeeping.customer.enums.CertMaterialTypeEnum;
import com.itxinfei.housekeeping.customer.enums.CertVerifyStatusEnum;
import com.itxinfei.housekeeping.customer.mapper.CertExamMapper;
import com.itxinfei.housekeeping.customer.mapper.CertExamQuestionMapper;
import com.itxinfei.housekeeping.customer.mapper.CertExamRecordMapper;
import com.itxinfei.housekeeping.customer.model.domain.CertExam;
import com.itxinfei.housekeeping.customer.model.domain.CertExamQuestion;
import com.itxinfei.housekeeping.customer.model.domain.CertExamRecord;
import com.itxinfei.housekeeping.customer.model.domain.ProviderCertMaterial;
import com.itxinfei.housekeeping.customer.model.dto.request.CertExamSubmitReqDTO;
import com.itxinfei.housekeeping.customer.model.dto.response.CertAccessStatusResDTO;
import com.itxinfei.housekeeping.customer.model.dto.response.CertExamResDTO;
import com.itxinfei.housekeeping.customer.model.dto.response.CertExamSubmitResDTO;
import com.itxinfei.housekeeping.customer.service.ICertExamService;
import com.itxinfei.housekeeping.customer.service.IProviderCertMaterialService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 准入考试服务实现（S4-B3 三关 + 客观题判分）。
 *
 * @author itxinfei（心飞为你飞）
 */
@Service
public class CertExamServiceImpl extends ServiceImpl<CertExamMapper, CertExam> implements ICertExamService {

    @Resource
    private CertExamRecordMapper examRecordMapper;
    @Resource
    private CertExamQuestionMapper questionMapper;
    @Resource
    private IProviderCertMaterialService certMaterialService;
    @Resource
    private CustomerConfigReader configReader;

    private static final String KEY_MAX_ATTEMPT = "cert.maxAttemptPerDay";
    private static final int MAX_ATTEMPT_FALLBACK = 3;

    @Override
    public List<CertExam> listActiveExams(Integer examType, Long serveTypeId) {
        LambdaQueryWrapper<CertExam> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CertExam::getStatus, 1)
                .eq(CertExam::getExamType, examType)
                .eq(serveTypeId != null, CertExam::getServeTypeId, serveTypeId)
                .orderByDesc(CertExam::getVersion);
        return baseMapper.selectList(wrapper);
    }

    @Override
    public void saveRecord(CertExamRecord record) {
        examRecordMapper.insert(record);
    }

    @Override
    public List<CertExamRecord> listRecords(Long providerId, Long examId) {
        LambdaQueryWrapper<CertExamRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CertExamRecord::getProviderId, providerId)
                .eq(CertExamRecord::getExamId, examId)
                .orderByAsc(CertExamRecord::getCreateTime);
        return examRecordMapper.selectList(wrapper);
    }

    @Override
    public List<CertExamResDTO> listMyExams(Long providerId) {
        List<CertExamResDTO> result = new ArrayList<>();
        // 三关顺序：1 入驻培训 → 2 服务意识 → 3 SOP；前一关未通过则后一关拦截
        List<CertExam> exams = listActiveExams(null, null);
        Map<Integer, List<CertExam>> byType = exams.stream()
                .collect(Collectors.groupingBy(CertExam::getExamType));

        boolean prevPassed = true;
        for (CertExamTypeEnum type : CertExamTypeEnum.values()) {
            List<CertExam> group = byType.getOrDefault(type.getCode(), List.of());
            if (CollUtil.isEmpty(group)) {
                // 考卷未配置：允许跳过，标记未配置，不伪造通过
                CertExamResDTO dto = new CertExamResDTO();
                dto.setExamType(type.getCode());
                dto.setPassed(false);
                dto.setBlockReason("考试未配置，已跳过");
                result.add(dto);
                continue;
            }
            for (CertExam exam : group) {
                CertExamResDTO dto = toResDTO(exam, providerId);
                if (!prevPassed) {
                    dto.setBlockReason("需先通过前一关考试");
                }
                result.add(dto);
            }
            // 本关任一考卷通过即视为本关通过
            boolean thisPassed = group.stream().anyMatch(e -> hasPassed(providerId, e.getId()));
            prevPassed = thisPassed;
        }
        return result;
    }

    @Override
    public CertExamSubmitResDTO submit(Long providerId, Long examId, CertExamSubmitReqDTO req) {
        CertExam exam = this.getById(examId);
        if (exam == null || !Integer.valueOf(1).equals(exam.getStatus())) {
            throw new BadRequestException("考卷不存在或已停用");
        }
        // 24 小时内限次（防刷题机）
        int maxAttempt = configReader.getInt(KEY_MAX_ATTEMPT, null, MAX_ATTEMPT_FALLBACK);
        long todayAttempts = countTodayAttempts(providerId, examId);
        if (todayAttempts >= maxAttempt) {
            throw new BadRequestException("今日作答次数已达上限，请明天再来");
        }

        List<CertExamQuestion> questions = questionMapper.selectList(
                new LambdaQueryWrapper<CertExamQuestion>().eq(CertExamQuestion::getExamId, examId)
                        .orderByAsc(CertExamQuestion::getSortNo));
        Map<Long, List<String>> answers = req == null || req.getAnswers() == null ? Map.of() : req.getAnswers();

        int score = 0;
        int totalScore = questions.stream().mapToInt(q -> ObjectUtil.defaultIfNull(q.getScore(), 0)).sum();
        for (CertExamQuestion q : questions) {
            List<String> picked = answers.getOrDefault(q.getId(), List.of());
            if (isAnswerCorrect(q.getAnswer(), picked)) {
                score += ObjectUtil.defaultIfNull(q.getScore(), 0);
            }
        }
        boolean passed = score >= ObjectUtil.defaultIfNull(exam.getPassScore(), 80);

        CertExamRecord record = new CertExamRecord();
        record.setProviderId(providerId);
        record.setExamId(examId);
        record.setScore(score);
        record.setPassed(passed ? 1 : 0);
        record.setAttemptNo((int) todayAttempts + 1);
        record.setAnswers(JsonUtils.toJsonStr(answers));
        record.setCreateTime(LocalDateTime.now());
        examRecordMapper.insert(record);

        // 通过后回写培训合格材料（cert_type=5，单一事实来源）
        if (passed) {
            upsertTrainingPassMaterial(providerId, exam);
        }

        CertExamSubmitResDTO res = new CertExamSubmitResDTO();
        res.setExamId(examId);
        res.setScore(score);
        res.setPassed(passed);
        res.setPassScore(exam.getPassScore());
        return res;
    }

    @Override
    public CertAccessStatusResDTO accessStatus(Long providerId) {
        CertAccessStatusResDTO status = new CertAccessStatusResDTO();
        List<String> reasons = new ArrayList<>();

        // 材料判定（复用 B2 准入决策）
        IProviderCertMaterialService.CertAccessDecision decision =
                certMaterialService.decideAccess(providerId, LocalDate.now());
        List<ProviderCertMaterial> materials = certMaterialService.listByProvider(providerId, null);
        List<CertAccessStatusResDTO.ProviderCertMaterialResDTO> materialDtos = materials.stream()
                .map(m -> {
                    CertAccessStatusResDTO.ProviderCertMaterialResDTO dto = new CertAccessStatusResDTO.ProviderCertMaterialResDTO();
                    dto.setCertType(m.getCertType());
                    dto.setVerifyStatus(m.getVerifyStatus());
                    dto.setExpireAt(m.getExpireAt() == null ? null : m.getExpireAt().toString());
                    dto.setReason(m.getRejectReason());
                    return dto;
                }).collect(Collectors.toList());
        status.setMaterials(materialDtos);
        if (!decision.isCanSeize()) {
            reasons.add(decision.getBlockReason());
        }

        // 考试判定
        List<CertExamResDTO> exams = listMyExams(providerId);
        status.setExams(exams);
        boolean examBlocked = exams.stream().anyMatch(e -> !Boolean.TRUE.equals(e.getPassed())
                && e.getBlockReason() != null && !e.getBlockReason().contains("未配置"));
        if (examBlocked) {
            reasons.add("尚有准入考试未通过");
        }

        status.setCanSeize(decision.isCanSeize() && !examBlocked);
        status.setMissingReasons(reasons);
        return status;
    }

    // ============================== 内部方法 ==============================

    private CertExamResDTO toResDTO(CertExam exam, Long providerId) {
        CertExamResDTO dto = new CertExamResDTO();
        dto.setExamId(exam.getId());
        dto.setExamType(exam.getExamType());
        dto.setServeTypeId(exam.getServeTypeId());
        dto.setTitle(exam.getTitle());
        dto.setQuestionCount(exam.getQuestionCount());
        dto.setPassScore(exam.getPassScore());
        dto.setPassed(hasPassed(providerId, exam.getId()));
        return dto;
    }

    private boolean hasPassed(Long providerId, Long examId) {
        return listRecords(providerId, examId).stream()
                .anyMatch(r -> Integer.valueOf(1).equals(r.getPassed()));
    }

    private long countTodayAttempts(Long providerId, Long examId) {
        LocalDateTime start = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LambdaQueryWrapper<CertExamRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CertExamRecord::getProviderId, providerId)
                .eq(CertExamRecord::getExamId, examId)
                .ge(CertExamRecord::getCreateTime, start);
        return examRecordMapper.selectCount(wrapper);
    }

    /**
     * 客观题判分：单选/判断单值精确匹配；多选答案按集合相等匹配。
     */
    private boolean isAnswerCorrect(String correct, List<String> picked) {
        if (ObjectUtil.isEmpty(correct) || CollUtil.isEmpty(picked)) {
            return false;
        }
        Set<String> correctSet = Arrays.stream(correct.split(","))
                .map(String::trim).filter(ObjectUtil::isNotEmpty).collect(Collectors.toSet());
        Set<String> pickedSet = new HashSet<>(picked);
        return correctSet.equals(pickedSet);
    }

    /**
     * 考试通过后写/更新培训合格材料（cert_type=5），不另建通过表。
     */
    private void upsertTrainingPassMaterial(Long providerId, CertExam exam) {
        List<ProviderCertMaterial> exist = certMaterialService.listByProvider(providerId, CertMaterialTypeEnum.TRAINING_PASS.getCode());
        ProviderCertMaterial material = CollUtil.isEmpty(exist) ? new ProviderCertMaterial() : exist.get(0);
        material.setProviderId(providerId);
        material.setProviderType(exam.getExamType());
        material.setCertType(CertMaterialTypeEnum.TRAINING_PASS.getCode());
        material.setVerifyStatus(CertVerifyStatusEnum.APPROVED.getCode());
        material.setVerifyAt(LocalDateTime.now());
        material.setRejectReason(null);
        material.setFileKey(null);
        if (material.getId() == null) {
            certMaterialService.save(material);
        } else {
            certMaterialService.updateById(material);
        }
    }
}
