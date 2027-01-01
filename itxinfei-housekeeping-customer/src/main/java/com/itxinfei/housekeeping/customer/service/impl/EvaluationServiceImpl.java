package com.itxinfei.housekeeping.customer.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itxinfei.housekeeping.api.customer.dto.request.EvaluationSubmitReqDTO;
import com.itxinfei.housekeeping.api.customer.dto.request.ScoreItem;
import com.itxinfei.housekeeping.api.foundations.SensitiveWordApi;
import com.itxinfei.housekeeping.api.orders.OrdersApi;
import com.itxinfei.housekeeping.api.orders.OrdersServeApi;
import com.itxinfei.housekeeping.api.orders.dto.response.OrderResDTO;
import com.itxinfei.housekeeping.api.orders.dto.response.ServeProviderIdResDTO;
import com.itxinfei.housekeeping.common.constants.UserType;
import com.itxinfei.housekeeping.common.expcetions.BadRequestException;
import com.itxinfei.housekeeping.common.expcetions.ForbiddenOperationException;
import com.itxinfei.housekeeping.common.model.CurrentUserInfo;
import com.itxinfei.housekeeping.common.model.PageResult;
import com.itxinfei.housekeeping.customer.mapper.EvaluationLikeMapper;
import com.itxinfei.housekeeping.customer.mapper.EvaluationMapper;
import com.itxinfei.housekeeping.customer.mapper.EvaluationReportMapper;
import com.itxinfei.housekeeping.customer.model.domain.CommonUser;
import com.itxinfei.housekeeping.customer.model.domain.Evaluation;
import com.itxinfei.housekeeping.customer.model.domain.EvaluationLike;
import com.itxinfei.housekeeping.customer.model.domain.EvaluationReport;
import com.itxinfei.housekeeping.customer.model.domain.ServeProvider;
import com.itxinfei.housekeeping.customer.model.dto.EvaluationSubmitDTO;
import com.itxinfei.housekeeping.customer.model.dto.request.AuditReqDTO;
import com.itxinfei.housekeeping.customer.model.dto.request.EvaluationAppendReqDTO;
import com.itxinfei.housekeeping.customer.model.dto.request.EvaluationAuditReqDTO;
import com.itxinfei.housekeeping.customer.model.dto.request.EvaluationOperationPageReqDTO;
import com.itxinfei.housekeeping.customer.model.dto.request.EvaluationPageByTargetReqDTO;
import com.itxinfei.housekeeping.customer.model.dto.request.EvaluationReplyReqDTO;
import com.itxinfei.housekeeping.customer.model.dto.request.LikeOrCancelReqDTO;
import com.itxinfei.housekeeping.customer.model.dto.request.EvaluationReportPageReqDTO;
import com.itxinfei.housekeeping.customer.model.dto.request.EvaluationReportHandleReqDTO;
import com.itxinfei.housekeeping.customer.model.dto.response.AllEvaluationSystemInfoResDTO;
import com.itxinfei.housekeeping.customer.model.dto.response.BooleanResDTO;
import com.itxinfei.housekeeping.customer.model.dto.response.EvaluationAndOrdersResDTO;
import com.itxinfei.housekeeping.customer.model.dto.response.EvaluationReportResDTO;
import com.itxinfei.housekeeping.customer.model.dto.response.EvaluationResDTO;
import com.itxinfei.housekeeping.customer.model.dto.response.EvaluationSystemInfoResDTO;
import com.itxinfei.housekeeping.customer.model.dto.response.EvaluationTokenDto;
import com.itxinfei.housekeeping.customer.properties.EvaluationProperties;
import com.itxinfei.housekeeping.customer.service.EvaluationService;
import com.itxinfei.housekeeping.customer.service.ICommonUserService;
import com.itxinfei.housekeeping.customer.service.IServeProviderService;
import com.itxinfei.housekeeping.mvc.utils.UserContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.regex.Pattern;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 评价服务 - 业务层（本地化实现）
 *
 * @author itxinfei（心飞为你飞）
 * @create 2023/9/11 16:19
 **/
@Service
@Slf4j
public class EvaluationServiceImpl implements EvaluationService {

    @Resource
    private EvaluationMapper evaluationMapper;
    @Resource
    private EvaluationLikeMapper evaluationLikeMapper;
    @Resource
    private EvaluationReportMapper evaluationReportMapper;
    @Resource
    private EvaluationProperties evaluationProperties;
    @Resource
    private OrdersApi ordersApi;
    @Resource
    private OrdersServeApi ordersServeApi;
    @Resource
    private IServeProviderService serveProviderService;
    @Resource
    private ICommonUserService commonUserService;
    @Resource
    private com.itxinfei.housekeeping.customer.config.CustomerConfigReader configReader;
    @Resource
    private SensitiveWordApi sensitiveWordApi;

    /**
     * 评价敏感词校验开关（参数中心 evaluation.sensitiveWordEnabled）
     */
    private static final String CONFIG_EVALUATION_SENSITIVE_WORD = "evaluation.sensitiveWordEnabled";

    /**
     * 敏感词本地缓存有效期（毫秒）
     */
    private static final long SENSITIVE_WORD_CACHE_MILLIS = 60_000L;

    /**
     * 敏感词缓存（volatile 保证可见性，到期整体替换）
     */
    private volatile java.util.List<String> sensitiveWordCache = java.util.Collections.emptyList();

    private volatile long sensitiveWordCacheTime = 0L;

    /**
     * 默认评价内容
     */
    private static final String DEFAULT_EVALUATION = "此用户没有填写评价，系统默认好评";

    /**
     * 默认匿名状态，0：不匿名，1：匿名
     */
    private static final Integer DEFAULT_ANONYMOUS_STATUS = 1;

    /**
     * 匿名用户展示昵称
     */
    private static final String ANONYMOUS_NICKNAME = "匿名用户";

    /**
     * 手机号等联系方式正则（内容安全拦截，GAP-EVL-001）
     */
    private static final Pattern CONTACT_PHONE_PATTERN = Pattern.compile("1[3-9]\\d{9}");

    /**
     * 中评分界值（未登记配置，保留默认）
     */
    private static final double MIDDLE_LEVEL_THRESHOLD = 3.0;

    /**
     * 已删除
     */
    private static final int DELETED = 1;

    /**
     * 未删除
     */
    private static final int NOT_DELETED = 0;

    /**
     * 审核状态：待审（GAP-EVL-001 人工队列）
     */
    private static final int AUDIT_PENDING = 0;

    /**
     * 审核状态：通过
     */
    private static final int AUDIT_PASSED = 1;

    /**
     * 审核状态：驳回
     */
    private static final int AUDIT_REJECTED = 2;

    /**
     * 发表评价
     *
     * @param evaluationSubmitReqDTO 发表评价请求体
     */
    @Override
    public BooleanResDTO submit(EvaluationSubmitReqDTO evaluationSubmitReqDTO) {
        //校验订单状态：决策 B——无 400 待评价态，已完成(500)且未评价、且在完成后可评价窗口内才可评
        OrderResDTO orderResDTO = ordersApi.queryById(evaluationSubmitReqDTO.getOrdersId());
        if (ObjectUtil.isNull(orderResDTO) || !ObjectUtil.equal(orderResDTO.getOrdersStatus(), 500)) {
            throw new ForbiddenOperationException("订单未完成，不可评价");
        }
        if (ObjectUtil.equal(orderResDTO.getEvaluationStatus(), 1)) {
            throw new ForbiddenOperationException("订单已评价，不可重复评价");
        }
        LocalDateTime finishTime = ObjectUtil.defaultIfNull(orderResDTO.getServeActualEndTime(), orderResDTO.getUpdateTime());
        // 可评价窗口优先读参数中心 order.evaluation.autoGoodDays，未命中回退 Nacos 配置 evaluationWindowDays，再兜底 15 日
        int fallbackWindow = ObjectUtil.defaultIfNull(evaluationProperties.getEvaluationWindowDays(), 15);
        Integer windowDays = configReader.getInt("order.evaluation.autoGoodDays", null, fallbackWindow);
        if (ObjectUtil.isNotNull(finishTime)
                && LocalDateTime.now().isAfter(finishTime.plusDays(windowDays))) {
            throw new ForbiddenOperationException("已超过可评价期限");
        }

        // 敏感词校验（GAP-EVL-001）：命中即拒绝提交
        checkSensitiveContent(evaluationSubmitReqDTO.getServeItemEvaluationContent());
        checkSensitiveContent(evaluationSubmitReqDTO.getServeProviderEvaluationContent());

        CurrentUserInfo currentUserInfo = evaluationSubmitReqDTO.getCurrentUserInfo();

        //提交服务项评价
        EvaluationResDTO serveItemEvaluationResDTO = queryByTargetTypeIdAndOrdersId(currentUserInfo, serveItemTargetTypeId(), evaluationSubmitReqDTO.getOrdersId());
        //针对该订单如果没有发表过该服务的评价才进行提交数据
        if (null == serveItemEvaluationResDTO) {
            requestSubmitServeItemEvaluation(evaluationSubmitReqDTO, currentUserInfo);
        }

        //提交服务人员/机构评价
        EvaluationResDTO serveProviderEvaluationResDTO = queryByTargetTypeIdAndOrdersId(currentUserInfo, serveProviderTargetTypeId(), evaluationSubmitReqDTO.getOrdersId());
        //针对该订单如果没有发表过该师傅的评价才进行提交数据
        if (null == serveProviderEvaluationResDTO) {
            requestSubmitServeProviderEvaluation(evaluationSubmitReqDTO, currentUserInfo);
        }

        //根据订单id评价
        ordersApi.evaluate(evaluationSubmitReqDTO.getOrdersId());

        return new BooleanResDTO(true);
    }

    /**
     * 提交服务项评价
     *
     * @param evaluationSubmitReqDTO 评价请求数据
     * @param currentUserInfo        当前用户数据
     */
    private void requestSubmitServeItemEvaluation(EvaluationSubmitReqDTO evaluationSubmitReqDTO, CurrentUserInfo currentUserInfo) {
        //查询订单
        OrderResDTO orderResDTO = ordersApi.queryById(evaluationSubmitReqDTO.getOrdersId());

        //组装评价数据
        EvaluationSubmitDTO evaluationSubmitDTO = new EvaluationSubmitDTO();
        evaluationSubmitDTO.setRelationId(orderResDTO.getId().toString());
        evaluationSubmitDTO.setTargetId(orderResDTO.getServeItemId().toString());
        evaluationSubmitDTO.setTargetName(orderResDTO.getServeItemName());
        evaluationSubmitDTO.setIsAnonymous(evaluationSubmitReqDTO.getIsAnonymous());
        evaluationSubmitDTO.setContent(evaluationSubmitReqDTO.getServeItemEvaluationContent());
        evaluationSubmitDTO.setPictureArray(evaluationSubmitReqDTO.getServeItemPictureArray());
        evaluationSubmitDTO.setScoreArray(evaluationSubmitReqDTO.getServeItemScoreItems());

        saveEvaluation(evaluationSubmitDTO, serveItemTargetTypeId(), currentUserInfo);
    }

    /**
     * 提交服务人员/机构评价
     *
     * @param evaluationSubmitReqDTO 评价请求数据
     * @param currentUserInfo        当前用户数据
     */
    private void requestSubmitServeProviderEvaluation(EvaluationSubmitReqDTO evaluationSubmitReqDTO, CurrentUserInfo currentUserInfo) {
        //查询服务人员/机构
        ServeProviderIdResDTO serveProviderIdResDTO = ordersServeApi.queryServeProviderIdByOrderId(evaluationSubmitReqDTO.getOrdersId());
        ServeProvider serveProvider = serveProviderService.getById(serveProviderIdResDTO.getServeProviderId());

        //组装评价数据
        EvaluationSubmitDTO evaluationSubmitDTO = new EvaluationSubmitDTO();
        evaluationSubmitDTO.setRelationId(evaluationSubmitReqDTO.getOrdersId().toString());
        evaluationSubmitDTO.setTargetId(serveProvider.getId().toString());
        evaluationSubmitDTO.setTargetName(serveProvider.getName());
        evaluationSubmitDTO.setIsAnonymous(evaluationSubmitReqDTO.getIsAnonymous());
        evaluationSubmitDTO.setContent(evaluationSubmitReqDTO.getServeProviderEvaluationContent());
        evaluationSubmitDTO.setScoreArray(evaluationSubmitReqDTO.getServeProviderScoreItems());

        saveEvaluation(evaluationSubmitDTO, serveProviderTargetTypeId(), currentUserInfo);

        // S4-B4：差评（scoreLevel=1）转人工复核，复核不过延长新手期单数；抽检驳回走运营复核后另行调用
        double avgScore = calcAvgScore(evaluationSubmitReqDTO.getServeProviderScoreItems());
        if (ObjectUtil.equal(1, calcScoreLevel(avgScore))) {
            ordersServeApi.extendNewbieStage(serveProvider.getId(), serveProviderIdResDTO.getCityCode());
        }

        //本地刷新师傅综合评分与好评率
        refreshServeProviderScore(serveProvider.getId());
    }

    /**
     * 保存评价数据
     *
     * @param evaluationSubmitDTO 评价提交数据
     * @param targetTypeId        评价类型id
     * @param currentUserInfo     当前用户数据
     */
    private void saveEvaluation(EvaluationSubmitDTO evaluationSubmitDTO, String targetTypeId, CurrentUserInfo currentUserInfo) {
        Evaluation evaluation = new Evaluation();
        evaluation.setId(IdUtil.getSnowflakeNextId());
        evaluation.setTargetTypeId(targetTypeId);
        evaluation.setTargetId(evaluationSubmitDTO.getTargetId());
        evaluation.setTargetName(evaluationSubmitDTO.getTargetName());
        evaluation.setRelationId(evaluationSubmitDTO.getRelationId());
        evaluation.setEvaluatorId(String.valueOf(currentUserInfo.getId()));
        evaluation.setEvaluatorName(currentUserInfo.getName());
        evaluation.setEvaluatorAvatar(currentUserInfo.getAvatar());
        evaluation.setIsAnonymous(evaluationSubmitDTO.getIsAnonymous());
        evaluation.setContent(evaluationSubmitDTO.getContent());
        if (ArrayUtil.isNotEmpty(evaluationSubmitDTO.getPictureArray())) {
            evaluation.setPictureArray(String.join(",", evaluationSubmitDTO.getPictureArray()));
        }
        if (ArrayUtil.isNotEmpty(evaluationSubmitDTO.getScoreArray())) {
            evaluation.setScoreArray(JSONUtil.toJsonStr(evaluationSubmitDTO.getScoreArray()));
        }
        //总分 = 评分项平均分
        double avgScore = calcAvgScore(evaluationSubmitDTO.getScoreArray());
        evaluation.setTotalScore(NumberUtil.round(avgScore, 1).doubleValue());
        evaluation.setScoreLevel(calcScoreLevel(avgScore));
        evaluation.setLikeNumber(0);
        evaluation.setReplyNumber(0);
        evaluation.setIsDeleted(NOT_DELETED);
        // 内容安全：拦截手机号等联系方式（GAP-EVL-001）
        if (containsContactPhone(evaluationSubmitDTO.getContent())) {
            throw new BadRequestException("评价内容不能包含手机号等联系方式");
        }
        // 人工审核队列（GAP-EVL-001）：首评带图先审后展示，纯文字直接通过；图片机审留待对接第三方
        evaluation.setAuditStatus(ArrayUtil.isNotEmpty(evaluationSubmitDTO.getPictureArray())
                ? AUDIT_PENDING : AUDIT_PASSED);
        evaluationMapper.insert(evaluation);
    }

    /**
     * 判断文本是否包含手机号等联系方式
     */
    private boolean containsContactPhone(String text) {
        return StrUtil.isNotBlank(text) && CONTACT_PHONE_PATTERN.matcher(text).find();
    }

    /**
     * 敏感词校验（GAP-EVL-001）：开关关闭、内容为空或词库不可用时直接放行
     *
     * @param content 评价文本内容
     */
    private void checkSensitiveContent(String content) {
        if (StrUtil.isBlank(content)) {
            return;
        }
        boolean enabled = configReader.getBoolean(CONFIG_EVALUATION_SENSITIVE_WORD, null, true);
        if (!enabled) {
            return;
        }
        for (String word : loadSensitiveWords()) {
            if (content.contains(word)) {
                log.warn("评价内容命中敏感词，已拦截 word={}", word);
                throw new BadRequestException("内容包含违规信息，请修改后再提交");
            }
        }
    }

    /**
     * 加载启用中的敏感词（60 秒本地缓存；远程失败降级为空列表，不阻断评价）
     */
    private java.util.List<String> loadSensitiveWords() {
        long now = System.currentTimeMillis();
        if (now - sensitiveWordCacheTime < SENSITIVE_WORD_CACHE_MILLIS) {
            return sensitiveWordCache;
        }
        try {
            java.util.List<String> words = sensitiveWordApi.enabledWords();
            sensitiveWordCache = words == null ? java.util.Collections.emptyList()
                    : words.stream().filter(StrUtil::isNotBlank).distinct().toList();
        } catch (Exception e) {
            log.warn("查询敏感词库失败，本次按空词库处理", e);
            sensitiveWordCache = java.util.Collections.emptyList();
        }
        sensitiveWordCacheTime = now;
        return sensitiveWordCache;
    }

    /**
     * 计算评分项平均分
     *
     * @param scoreArray 评分项
     * @return 平均分
     */
    private double calcAvgScore(ScoreItem[] scoreArray) {
        if (ArrayUtil.isEmpty(scoreArray)) {
            return 5.0;
        }
        double sum = 0;
        for (ScoreItem scoreItem : scoreArray) {
            if (null != scoreItem && null != scoreItem.getScore()) {
                sum += scoreItem.getScore();
            }
        }
        return sum / scoreArray.length;
    }

    /**
     * 计算评价等级，1差评，2中评，3好评
     *
     * @param avgScore 平均分
     * @return 评价等级
     */
    private Integer calcScoreLevel(double avgScore) {
        // 好评阈值读参数中心 evaluation.goodScoreThreshold，默认 4.5
        double goodThreshold = configReader.getDecimal("evaluation.goodScoreThreshold", null, BigDecimal.valueOf(4.5)).doubleValue();
        if (avgScore >= goodThreshold) {
            return 3;
        }
        if (avgScore >= MIDDLE_LEVEL_THRESHOLD) {
            return 2;
        }
        return 1;
    }

    /**
     * 根据对象属性分页查询评价列表
     *
     * @param evaluationPageByTargetReqDTO 分页查询请求体
     * @return 分页结果
     */
    @Override
    public List<EvaluationResDTO> pageByTarget(EvaluationPageByTargetReqDTO evaluationPageByTargetReqDTO) {
        CurrentUserInfo currentUserInfo = UserContext.currentUser();

        //如果是用户端请求，查询的评价为服务项评价
        if (ObjectUtil.equal(UserType.C_USER, currentUserInfo.getUserType())) {
            evaluationPageByTargetReqDTO.setTargetTypeId(serveItemTargetTypeId());
        }

        LambdaQueryWrapper<Evaluation> wrapper = Wrappers.lambdaQuery(Evaluation.class)
                .eq(Evaluation::getTargetTypeId, evaluationPageByTargetReqDTO.getTargetTypeId())
                .eq(StrUtil.isNotBlank(evaluationPageByTargetReqDTO.getTargetId()), Evaluation::getTargetId, evaluationPageByTargetReqDTO.getTargetId())
                //只查询好评
                .eq(Evaluation::getScoreLevel, 3)
                //公开口碑墙仅展示审核通过的评价（GAP-EVL-001）
                .eq(Evaluation::getAuditStatus, AUDIT_PASSED)
                .eq(Evaluation::getIsDeleted, NOT_DELETED);
        //排序：1按评价时间，2按热度
        if (ObjectUtil.equal(2, evaluationPageByTargetReqDTO.getSortBy())) {
            wrapper.orderByDesc(Evaluation::getLikeNumber);
        }
        wrapper.orderByDesc(Evaluation::getCreateTime);

        Integer pageNo = ObjectUtil.defaultIfNull(evaluationPageByTargetReqDTO.getPageNo(), 1);
        Integer pageSize = ObjectUtil.defaultIfNull(evaluationPageByTargetReqDTO.getPageSize(), 10);
        Page<Evaluation> page = evaluationMapper.selectPage(new Page<>(pageNo, pageSize), wrapper);

        if (CollUtil.isEmpty(page.getRecords())) {
            return Collections.emptyList();
        }
        return page.getRecords().stream().map(e -> toResDTO(e, true)).collect(Collectors.toList());
    }

    /**
     * 删除评价
     *
     * @param id 评价id
     */
    @Override
    public void delete(String id) {
        Evaluation evaluation = evaluationMapper.selectById(id);
        if (null == evaluation || ObjectUtil.equal(DELETED, evaluation.getIsDeleted())) {
            throw new ForbiddenOperationException("评价不存在");
        }
        //仅评价人可删除
        if (!String.valueOf(UserContext.currentUserId()).equals(evaluation.getEvaluatorId())) {
            throw new ForbiddenOperationException("无权删除该评价");
        }
        evaluation.setIsDeleted(DELETED);
        evaluationMapper.updateById(evaluation);
    }

    /**
     * 点赞或取消点赞
     *
     * @param likeOrCancelReqDTO 点赞请求数据
     */
    @Override
    public void likeOrCancel(LikeOrCancelReqDTO likeOrCancelReqDTO) {
        String currentUserId = String.valueOf(UserContext.currentUserId());
        LambdaQueryWrapper<EvaluationLike> likeWrapper = Wrappers.lambdaQuery(EvaluationLike.class)
                .eq(EvaluationLike::getEvaluationId, likeOrCancelReqDTO.getId())
                .eq(EvaluationLike::getUserId, currentUserId);
        boolean liked = evaluationLikeMapper.selectCount(likeWrapper) > 0;

        if (ObjectUtil.equal(1, likeOrCancelReqDTO.getState()) && !liked) {
            EvaluationLike evaluationLike = new EvaluationLike();
            evaluationLike.setId(IdUtil.getSnowflakeNextId());
            evaluationLike.setEvaluationId(likeOrCancelReqDTO.getId());
            evaluationLike.setUserId(currentUserId);
            evaluationLikeMapper.insert(evaluationLike);
        } else if (ObjectUtil.equal(0, likeOrCancelReqDTO.getState()) && liked) {
            evaluationLikeMapper.delete(likeWrapper);
        }

        //同步点赞数
        Long likeCount = evaluationLikeMapper.selectCount(Wrappers.lambdaQuery(EvaluationLike.class)
                .eq(EvaluationLike::getEvaluationId, likeOrCancelReqDTO.getId()));
        Evaluation evaluation = new Evaluation();
        evaluation.setId(Long.valueOf(likeOrCancelReqDTO.getId()));
        evaluation.setLikeNumber(likeCount.intValue());
        evaluationMapper.updateById(evaluation);
    }

    /**
     * 用户举报
     *
     * @param auditReqDTO 举报请求
     */
    @Override
    public void userReport(AuditReqDTO auditReqDTO) {
        String currentUserId = String.valueOf(UserContext.currentUserId());
        //幂等：同一用户对同一评价已存在待处理举报则不再重复记录
        Long count = evaluationReportMapper.selectCount(Wrappers.lambdaQuery(EvaluationReport.class)
                .eq(EvaluationReport::getEvaluationId, auditReqDTO.getBizId())
                .eq(EvaluationReport::getReportUserId, currentUserId)
                .eq(EvaluationReport::getStatus, 0));
        if (count > 0) {
            return;
        }
        EvaluationReport evaluationReport = new EvaluationReport();
        evaluationReport.setId(IdUtil.getSnowflakeNextId());
        evaluationReport.setEvaluationId(auditReqDTO.getBizId());
        evaluationReport.setReportUserId(currentUserId);
        evaluationReport.setBizType(ObjectUtil.defaultIfNull(auditReqDTO.getBizType(), 1));
        evaluationReport.setReason(auditReqDTO.getReason());
        evaluationReport.setStatus(0);
        evaluationReportMapper.insert(evaluationReport);
    }

    /**
     * 分页查询当前用户评价列表
     *
     * @param pageNo   页码，默认为1
     * @param pageSize 页面大小，默认为10
     * @return 当前用户评价列表
     */
    @Override
    public List<EvaluationAndOrdersResDTO> pageByCurrentUser(Integer pageNo, Integer pageSize) {
        LambdaQueryWrapper<Evaluation> wrapper = Wrappers.lambdaQuery(Evaluation.class)
                .eq(Evaluation::getTargetTypeId, serveItemTargetTypeId())
                .eq(Evaluation::getEvaluatorId, String.valueOf(UserContext.currentUserId()))
                .eq(Evaluation::getIsDeleted, NOT_DELETED)
                .orderByDesc(Evaluation::getCreateTime);
        Page<Evaluation> page = evaluationMapper.selectPage(new Page<>(pageNo, pageSize), wrapper);
        return toAndOrdersResDTOList(page.getRecords());
    }

    /**
     * 根据评价等级分页查询当前用户评价列表
     *
     * @param scoreLevel 评价等级，1差评，2中评，3好评
     * @param pageNo     页码
     * @param pageSize   页面大小
     * @return 评价列表
     */
    @Override
    public List<EvaluationAndOrdersResDTO> pageByCurrentUserAndScoreLevel(Integer scoreLevel, Integer pageNo, Integer pageSize) {
        LambdaQueryWrapper<Evaluation> wrapper = Wrappers.lambdaQuery(Evaluation.class)
                .eq(Evaluation::getTargetTypeId, serveProviderTargetTypeId())
                .eq(Evaluation::getTargetId, String.valueOf(UserContext.currentUserId()))
                .eq(ObjectUtil.isNotEmpty(scoreLevel), Evaluation::getScoreLevel, scoreLevel)
                .eq(Evaluation::getIsDeleted, NOT_DELETED)
                .orderByDesc(Evaluation::getCreateTime);
        Page<Evaluation> page = evaluationMapper.selectPage(new Page<>(pageNo, pageSize), wrapper);
        return toAndOrdersResDTOList(page.getRecords());
    }

    /**
     * 根据订单id列表查询师傅评分
     *
     * @param orderIds 订单id列表
     * @return 评分
     */
    @Override
    public Map<String, Double> queryServeProviderScoreByOrdersId(List<Long> orderIds) {
        if (CollUtil.isEmpty(orderIds)) {
            return Collections.emptyMap();
        }
        List<String> orderIdStrs = orderIds.stream().map(String::valueOf).collect(Collectors.toList());
        List<Evaluation> list = evaluationMapper.selectList(Wrappers.lambdaQuery(Evaluation.class)
                .eq(Evaluation::getTargetTypeId, serveProviderTargetTypeId())
                .in(Evaluation::getRelationId, orderIdStrs)
                .eq(Evaluation::getIsDeleted, NOT_DELETED));
        return list.stream().collect(Collectors.toMap(Evaluation::getRelationId, Evaluation::getTotalScore, (a, b) -> a));
    }

    /**
     * 获取评价系统信息
     *
     * @return 评价系统信息
     */
    @Override
    public EvaluationTokenDto getEvaluationInfo() {
        //评价已本地化，无外部评价系统，返回空token
        return new EvaluationTokenDto("");
    }

    /**
     * 根据对象类型和订单id查询评价
     *
     * @param currentUserInfo 当前用户信息
     * @param targetTypeId    对象类型id
     * @param ordersId        订单id
     * @return 评价
     */
    @Override
    public EvaluationResDTO queryByTargetTypeIdAndOrdersId(CurrentUserInfo currentUserInfo, String targetTypeId, Long ordersId) {
        // 不用 last("limit 1")：与分页拦截器叠加成非法 SQL（见 05 清单 P1-3）
        List<Evaluation> list = evaluationMapper.selectList(Wrappers.lambdaQuery(Evaluation.class)
                .eq(Evaluation::getTargetTypeId, targetTypeId)
                .eq(Evaluation::getRelationId, String.valueOf(ordersId))
                .eq(Evaluation::getIsDeleted, NOT_DELETED));
        if (CollUtil.isEmpty(list)) {
            return null;
        }
        return toResDTO(list.get(0), false);
    }

    /**
     * 查询所有的评价配置信息
     *
     * @return 评价配置信息
     */
    @Override
    @Cacheable(value = "JZ_CACHE", key = "'ALL_EVALUATION_CONFIG'", cacheManager = "cacheManagerOneDay")
    public AllEvaluationSystemInfoResDTO findAllSystemInfo(CurrentUserInfo currentUserInfo) {
        //查询服务项配置信息
        EvaluationSystemInfoResDTO serveItemSystemInfo = buildSystemInfo(serveItemTargetTypeId(), currentUserInfo);

        //查询师傅配置信息
        EvaluationSystemInfoResDTO serveProviderSystemInfo = buildSystemInfo(serveProviderTargetTypeId(), currentUserInfo);

        return new AllEvaluationSystemInfoResDTO(serveItemSystemInfo, serveProviderSystemInfo);
    }

    /**
     * 自动评价
     *
     * @param evaluationSubmitReqDTO 评价信息
     */
    @Override
    public void autoEvaluate(EvaluationSubmitReqDTO evaluationSubmitReqDTO) {
        //1.查询当前用户信息
        CommonUser commonUser = commonUserService.getById(evaluationSubmitReqDTO.getUserId());
        CurrentUserInfo currentUserInfo = new CurrentUserInfo(commonUser.getId(), commonUser.getNickname(), commonUser.getAvatar(), UserType.C_USER);

        //2.封装服务项默认评分数据
        List<EvaluationSystemInfoResDTO.ScoreConfig> serveItemScoreConfigList = scoreConfigList(serveItemTargetTypeId());
        List<ScoreItem> serveItemScoreList = serveItemScoreConfigList.stream()
                .filter(EvaluationSystemInfoResDTO.ScoreConfig::getEnabled)
                .map(s -> ScoreItem.defaultScoreItem(s.getItemId(), s.getItemName()))
                .collect(Collectors.toList());

        //3.封装师傅默认评分数据
        List<EvaluationSystemInfoResDTO.ScoreConfig> serveProviderScoreConfigList = scoreConfigList(serveProviderTargetTypeId());
        List<ScoreItem> serveProviderScoreList = serveProviderScoreConfigList.stream()
                .filter(EvaluationSystemInfoResDTO.ScoreConfig::getEnabled)
                .map(s -> ScoreItem.defaultScoreItem(s.getItemId(), s.getItemName()))
                .collect(Collectors.toList());

        //4.封装默认评价内容、默认评分、默认匿名信息
        evaluationSubmitReqDTO.setServeItemEvaluationContent(DEFAULT_EVALUATION);
        evaluationSubmitReqDTO.setServeItemScoreItems(ArrayUtil.toArray(serveItemScoreList, ScoreItem.class));
        evaluationSubmitReqDTO.setServeProviderEvaluationContent(DEFAULT_EVALUATION);
        evaluationSubmitReqDTO.setServeProviderScoreItems(ArrayUtil.toArray(serveProviderScoreList, ScoreItem.class));
        evaluationSubmitReqDTO.setIsAnonymous(DEFAULT_ANONYMOUS_STATUS);

        //5.提交服务项评价
        EvaluationResDTO serveItemEvaluationResDTO = queryByTargetTypeIdAndOrdersId(currentUserInfo, serveItemTargetTypeId(), evaluationSubmitReqDTO.getOrdersId());
        //针对该订单如果没有发表过该服务的评价才进行提交数据
        if (null == serveItemEvaluationResDTO) {
            requestSubmitServeItemEvaluation(evaluationSubmitReqDTO, currentUserInfo);
        }

        //6.提交服务人员/机构评价
        EvaluationResDTO serveProviderEvaluationResDTO = queryByTargetTypeIdAndOrdersId(currentUserInfo, serveProviderTargetTypeId(), evaluationSubmitReqDTO.getOrdersId());
        //针对该订单如果没有发表过该师傅的评价才进行提交数据
        if (null == serveProviderEvaluationResDTO) {
            requestSubmitServeProviderEvaluation(evaluationSubmitReqDTO, currentUserInfo);
        }
    }

    /**
     * 追评（CU-EVL-002）：首评后追评窗口内可追加 1 次，追加内容单独展示，不改首评星级。
     */
    @Override
    public BooleanResDTO append(EvaluationAppendReqDTO req) {
        if (ObjectUtil.isNull(req) || ObjectUtil.isNull(req.getOrdersId())) {
            throw new BadRequestException("订单信息缺失");
        }
        Long userId = UserContext.currentUserId();
        if (ObjectUtil.isNull(userId)) {
            throw new ForbiddenOperationException("请先登录");
        }
        String userIdStr = String.valueOf(userId);
        // 查该订单当前用户的首评记录（服务项 + 师傅两条）
        List<Evaluation> list = evaluationMapper.selectList(Wrappers.lambdaQuery(Evaluation.class)
                .eq(Evaluation::getRelationId, String.valueOf(req.getOrdersId()))
                .eq(Evaluation::getEvaluatorId, userIdStr)
                .eq(Evaluation::getIsDeleted, NOT_DELETED));
        if (CollUtil.isEmpty(list)) {
            throw new ForbiddenOperationException("首评不存在，无法追评");
        }
        // 追评窗口：首评时间 + appendDays（配置 order.evaluation.appendDays，默认 7 日）
        int appendDays = configReader.getInt("order.evaluation.appendDays", null, 7);
        LocalDateTime now = LocalDateTime.now();
        for (Evaluation evaluation : list) {
            if (ObjectUtil.isNotNull(evaluation.getAppendTime())) {
                throw new ForbiddenOperationException("已追评，不可重复追加");
            }
            if (ObjectUtil.isNotNull(evaluation.getCreateTime())
                    && now.isAfter(evaluation.getCreateTime().plusDays(appendDays))) {
                throw new ForbiddenOperationException("已超过追评期限");
            }
        }
        // 内容/图片校验：二者不能全空，内容 ≤500 字，图片 ≤6 张
        String content = StrUtil.trim(req.getAppendContent());
        String[] pictures = req.getAppendPictureArray();
        if (StrUtil.isBlank(content) && ArrayUtil.isEmpty(pictures)) {
            throw new BadRequestException("追评内容或图片不能为空");
        }
        if (StrUtil.isNotBlank(content) && content.length() > 500) {
            throw new BadRequestException("追评内容不能超过 500 字");
        }
        if (containsContactPhone(content)) {
            throw new BadRequestException("追评内容不能包含手机号等联系方式");
        }
        // 敏感词校验（GAP-EVL-001）
        checkSensitiveContent(content);
        if (ArrayUtil.isNotEmpty(pictures) && pictures.length > 6) {
            throw new BadRequestException("追评图片最多 6 张");
        }
        String pictureStr = ArrayUtil.isEmpty(pictures) ? null : String.join(",", pictures);
        // 仅补追评字段，不动首评评分/等级，也不刷新服务者评分
        for (Evaluation evaluation : list) {
            Evaluation update = new Evaluation();
            update.setId(evaluation.getId());
            update.setAppendContent(StrUtil.isBlank(content) ? null : content);
            update.setAppendPictureArray(pictureStr);
            update.setAppendTime(now);
            // 追评新增图片需重新进入人工审核；纯文字追评保持原审核状态（GAP-EVL-001）
            if (ArrayUtil.isNotEmpty(pictures)) {
                update.setAuditStatus(AUDIT_PENDING);
                update.setAuditBy(null);
                update.setAuditTime(null);
                update.setAuditRemark(null);
            }
            evaluationMapper.updateById(update);
        }
        return new BooleanResDTO(true);
    }

    /**
     * 运营端分页查询评价列表（全等级，支持类型/对象/等级/关键词/时间窗）。
     */
    @Override
    public PageResult<EvaluationResDTO> pageOperation(EvaluationOperationPageReqDTO req) {
        LambdaQueryWrapper<Evaluation> wrapper = Wrappers.lambdaQuery(Evaluation.class)
                .eq(StrUtil.isNotBlank(req.getTargetTypeId()), Evaluation::getTargetTypeId, req.getTargetTypeId())
                .eq(StrUtil.isNotBlank(req.getTargetId()), Evaluation::getTargetId, req.getTargetId())
                .eq(ObjectUtil.isNotNull(req.getScoreLevel()), Evaluation::getScoreLevel, req.getScoreLevel())
                .eq(ObjectUtil.isNotNull(req.getAuditStatus()), Evaluation::getAuditStatus, req.getAuditStatus())
                .and(StrUtil.isNotBlank(req.getKeyword()), w -> w
                        .like(Evaluation::getContent, req.getKeyword())
                        .or().like(Evaluation::getTargetName, req.getKeyword())
                        .or().like(Evaluation::getEvaluatorName, req.getKeyword()))
                .ge(ObjectUtil.isNotNull(req.getMinTime()), Evaluation::getCreateTime, req.getMinTime())
                .le(ObjectUtil.isNotNull(req.getMaxTime()), Evaluation::getCreateTime, req.getMaxTime())
                .eq(Evaluation::getIsDeleted, NOT_DELETED)
                .orderByDesc(Evaluation::getCreateTime);

        long pageNo = ObjectUtil.defaultIfNull(req.getPageNo(), 1L);
        long pageSize = ObjectUtil.defaultIfNull(req.getPageSize(), 10L);
        Page<Evaluation> page = evaluationMapper.selectPage(new Page<>(pageNo, pageSize), wrapper);

        List<EvaluationResDTO> list = CollUtil.isEmpty(page.getRecords())
                ? Collections.emptyList()
                : page.getRecords().stream().map(e -> toResDTO(e, false)).collect(Collectors.toList());
        return PageResult.of(list, (int) pageSize, page.getPages(), page.getTotal());
    }

    /**
     * 运营端回复评价（覆盖式回复，记录回复人与回复时间）。
     */
    @Override
    public void reply(EvaluationReplyReqDTO req) {
        if (ObjectUtil.isNull(req) || StrUtil.isBlank(req.getId())) {
            throw new BadRequestException("评价信息缺失");
        }
        String content = StrUtil.trim(req.getReplyContent());
        if (StrUtil.isBlank(content)) {
            throw new BadRequestException("回复内容不能为空");
        }
        if (content.length() > 500) {
            throw new BadRequestException("回复内容不能超过 500 字");
        }
        Evaluation evaluation = evaluationMapper.selectById(req.getId());
        if (null == evaluation || ObjectUtil.equal(DELETED, evaluation.getIsDeleted())) {
            throw new ForbiddenOperationException("评价不存在");
        }
        CurrentUserInfo currentUser = UserContext.currentUser();
        Evaluation update = new Evaluation();
        update.setId(evaluation.getId());
        update.setReplyContent(content);
        update.setReplyTime(LocalDateTime.now());
        update.setReplyBy(ObjectUtil.isNull(currentUser) ? null : currentUser.getName());
        update.setReplyNumber(1);
        evaluationMapper.updateById(update);
    }

    /**
     * 运营端删除评价（逻辑删除，放开评价人本人限制）。
     */
    @Override
    public void deleteByOperation(String id) {
        Evaluation evaluation = evaluationMapper.selectById(id);
        if (null == evaluation || ObjectUtil.equal(DELETED, evaluation.getIsDeleted())) {
            throw new ForbiddenOperationException("评价不存在");
        }
        evaluation.setIsDeleted(DELETED);
        evaluationMapper.updateById(evaluation);
    }

    /**
     * 运营端审核评价（GAP-EVL-001 人工队列）：通过/驳回，记录审核人与备注。
     */
    @Override
    public void audit(String id, EvaluationAuditReqDTO req) {
        if (StrUtil.isBlank(id)) {
            throw new BadRequestException("评价信息缺失");
        }
        if (ObjectUtil.isNull(req)
                || (!ObjectUtil.equal(AUDIT_PASSED, req.getStatus()) && !ObjectUtil.equal(AUDIT_REJECTED, req.getStatus()))) {
            throw new BadRequestException("审核结果不合法");
        }
        String remark = StrUtil.trim(req.getRemark());
        if (ObjectUtil.equal(AUDIT_REJECTED, req.getStatus()) && StrUtil.isBlank(remark)) {
            throw new BadRequestException("驳回时需填写原因");
        }
        Evaluation evaluation = evaluationMapper.selectById(id);
        if (null == evaluation || ObjectUtil.equal(DELETED, evaluation.getIsDeleted())) {
            throw new ForbiddenOperationException("评价不存在");
        }
        CurrentUserInfo currentUser = UserContext.currentUser();
        String auditor = ObjectUtil.isNull(currentUser) ? null : currentUser.getName();
        // 通过时清空驳回原因；用 UpdateWrapper 显式 set null，规避 MP 默认忽略空字段不更新
        var updateWrapper = Wrappers.<Evaluation>lambdaUpdate()
                .eq(Evaluation::getId, evaluation.getId())
                .set(Evaluation::getAuditStatus, req.getStatus())
                .set(Evaluation::getAuditBy, auditor)
                .set(Evaluation::getAuditTime, LocalDateTime.now())
                .set(Evaluation::getAuditRemark, ObjectUtil.equal(AUDIT_PASSED, req.getStatus()) ? null : remark);
        evaluationMapper.update(null, updateWrapper);
    }

    /**
     * 运营端举报记录分页查询（OP-EVL-002）。
     */
    @Override
    public PageResult<EvaluationReportResDTO> pageReport(EvaluationReportPageReqDTO req) {
        LambdaQueryWrapper<EvaluationReport> wrapper = Wrappers.lambdaQuery(EvaluationReport.class)
                .eq(ObjectUtil.isNotNull(req.getStatus()), EvaluationReport::getStatus, req.getStatus())
                .eq(ObjectUtil.isNotNull(req.getReason()), EvaluationReport::getReason, req.getReason())
                .eq(StrUtil.isNotBlank(req.getEvaluationId()), EvaluationReport::getEvaluationId, req.getEvaluationId())
                .orderByDesc(EvaluationReport::getCreateTime);

        long pageNo = ObjectUtil.defaultIfNull(req.getPageNo(), 1L);
        long pageSize = ObjectUtil.defaultIfNull(req.getPageSize(), 10L);
        Page<EvaluationReport> page = evaluationReportMapper.selectPage(new Page<>(pageNo, pageSize), wrapper);

        List<EvaluationReport> records = page.getRecords();
        if (CollUtil.isEmpty(records)) {
            return PageResult.of(Collections.emptyList(), (int) pageSize, page.getPages(), page.getTotal());
        }
        List<String> evaluationIds = records.stream()
                .map(EvaluationReport::getEvaluationId).distinct().collect(Collectors.toList());
        Map<String, Evaluation> evaluationMap = evaluationMapper.selectBatchIds(evaluationIds).stream()
                .collect(Collectors.toMap(e -> String.valueOf(e.getId()), e -> e, (a, b) -> a));

        List<EvaluationReportResDTO> list = records.stream().map(r -> {
            EvaluationReportResDTO dto = new EvaluationReportResDTO();
            dto.setId(r.getId());
            dto.setEvaluationId(r.getEvaluationId());
            dto.setReportUserId(r.getReportUserId());
            dto.setBizType(r.getBizType());
            dto.setReason(r.getReason());
            dto.setStatus(r.getStatus());
            dto.setReportPictures(r.getReportPictures());
            dto.setHandleBy(r.getHandleBy());
            dto.setHandleName(r.getHandleName());
            dto.setHandleRemark(r.getHandleRemark());
            dto.setHandleResult(r.getHandleResult());
            dto.setHandleTime(r.getHandleTime());
            dto.setCreateTime(r.getCreateTime());
            Evaluation evaluation = evaluationMap.get(r.getEvaluationId());
            if (ObjectUtil.isNotNull(evaluation)) {
                dto.setTargetName(evaluation.getTargetName());
                dto.setScoreLevel(evaluation.getScoreLevel());
                dto.setContent(evaluation.getContent());
                dto.setRelationId(evaluation.getRelationId());
            }
            return dto;
        }).collect(Collectors.toList());
        return PageResult.of(list, (int) pageSize, page.getPages(), page.getTotal());
    }

    /**
     * 运营端处理举报（OP-EVL-002）：hide 隐藏评价/警告用户，reject 驳回举报；必填处理说明。
     */
    @Override
    public void handleReport(String id, EvaluationReportHandleReqDTO req) {
        if (StrUtil.isBlank(id)) {
            throw new BadRequestException("举报记录缺失");
        }
        EvaluationReport report = evaluationReportMapper.selectById(id);
        if (null == report) {
            throw new ForbiddenOperationException("举报记录不存在");
        }
        if (!ObjectUtil.equal(0, report.getStatus())) {
            throw new BadRequestException("该举报已处理，请勿重复操作");
        }
        String action = StrUtil.trim(req.getAction());
        String remark = StrUtil.trim(req.getRemark());
        if (StrUtil.isBlank(remark)) {
            throw new BadRequestException("处理说明不能为空");
        }
        boolean hide = ObjectUtil.equal("hide", action);
        boolean reject = ObjectUtil.equal("reject", action);
        if (!hide && !reject) {
            throw new BadRequestException("处理动作不合法");
        }
        // 隐藏评价走逻辑删除，保留原始内容与操作日志，不做物理删除
        if (hide) {
            deleteByOperation(report.getEvaluationId());
        }
        CurrentUserInfo currentUser = UserContext.currentUser();
        report.setStatus(reject ? 2 : 1);
        report.setHandleResult(reject ? 2 : 1);
        report.setHandleBy(ObjectUtil.isNull(currentUser) ? null : String.valueOf(currentUser.getId()));
        report.setHandleName(ObjectUtil.isNull(currentUser) ? null : currentUser.getName());
        report.setHandleRemark(remark);
        report.setHandleTime(LocalDateTime.now());
        evaluationReportMapper.updateById(report);
    }

    /**
     * 构建评价配置信息
     *
     * @param targetTypeId    评价类型id
     * @param currentUserInfo 当前用户信息
     * @return 评价配置信息
     */
    private EvaluationSystemInfoResDTO buildSystemInfo(String targetTypeId, CurrentUserInfo currentUserInfo) {
        EvaluationSystemInfoResDTO systemInfoResDTO = new EvaluationSystemInfoResDTO();
        systemInfoResDTO.setCurrentUser(new EvaluationSystemInfoResDTO.UserInfo(
                String.valueOf(currentUserInfo.getId()), currentUserInfo.getName(), currentUserInfo.getAvatar()));

        EvaluationSystemInfoResDTO.EvaluationConfig evaluationConfig = new EvaluationSystemInfoResDTO.EvaluationConfig();
        evaluationConfig.setCanReply(false);
        evaluationConfig.setCanScore(true);
        evaluationConfig.setCanAnonymous(true);
        evaluationConfig.setCanLike(true);
        evaluationConfig.setCanUpdate(false);
        evaluationConfig.setCanDelete(true);
        evaluationConfig.setCanReport(true);
        evaluationConfig.setCanAppend(true);
        evaluationConfig.setAppendWordNum(500);
        evaluationConfig.setCanAddImg(true);
        evaluationConfig.setContentWordNum(500);
        evaluationConfig.setScoreConfigList(scoreConfigList(targetTypeId));
        systemInfoResDTO.setEvaluationConfig(evaluationConfig);

        EvaluationSystemInfoResDTO.ReplyConfig replyConfig = new EvaluationSystemInfoResDTO.ReplyConfig();
        replyConfig.setCanReply(false);
        replyConfig.setCanUpdate(false);
        replyConfig.setCanDelete(false);
        replyConfig.setCanReport(false);
        replyConfig.setCanAnonymous(false);
        replyConfig.setCanLike(false);
        replyConfig.setCanAddImg(false);
        replyConfig.setContentWordNum(200);
        systemInfoResDTO.setReplyConfig(replyConfig);
        return systemInfoResDTO;
    }

    /**
     * 评分项配置（本地静态配置）
     *
     * @param targetTypeId 评价类型id
     * @return 评分项列表
     */
    private List<EvaluationSystemInfoResDTO.ScoreConfig> scoreConfigList(String targetTypeId) {
        List<EvaluationSystemInfoResDTO.ScoreConfig> list = new ArrayList<>();
        if (serveProviderTargetTypeId().equals(targetTypeId)) {
            list.add(buildScoreConfig("1", "服务态度", 1));
            list.add(buildScoreConfig("2", "专业水平", 1));
            list.add(buildScoreConfig("3", "准时性", 1));
        } else {
            list.add(buildScoreConfig("1", "服务质量", 1));
            list.add(buildScoreConfig("2", "服务态度", 1));
            list.add(buildScoreConfig("3", "价格合理", 1));
        }
        return list;
    }

    private EvaluationSystemInfoResDTO.ScoreConfig buildScoreConfig(String itemId, String itemName, Integer weight) {
        EvaluationSystemInfoResDTO.ScoreConfig scoreConfig = new EvaluationSystemInfoResDTO.ScoreConfig();
        scoreConfig.setItemId(itemId);
        scoreConfig.setItemName(itemName);
        scoreConfig.setWeight(weight);
        scoreConfig.setEnabled(true);
        return scoreConfig;
    }

    /**
     * 本地刷新师傅综合评分与好评率
     *
     * @param serveProviderId 服务人员/机构id
     */
    private void refreshServeProviderScore(Long serveProviderId) {
        List<Evaluation> list = evaluationMapper.selectList(Wrappers.lambdaQuery(Evaluation.class)
                .eq(Evaluation::getTargetTypeId, serveProviderTargetTypeId())
                .eq(Evaluation::getTargetId, String.valueOf(serveProviderId))
                .eq(Evaluation::getAuditStatus, AUDIT_PASSED)
                .eq(Evaluation::getIsDeleted, NOT_DELETED));
        if (CollUtil.isEmpty(list)) {
            serveProviderService.updateScoreById(serveProviderId, 5.0, "0.0%");
            return;
        }
        double totalScore = list.stream().mapToDouble(Evaluation::getTotalScore).sum();
        long goodLevelCount = list.stream().filter(e -> ObjectUtil.equal(3, e.getScoreLevel())).count();
        Double score = NumberUtil.round(totalScore / list.size(), 1).doubleValue();
        String goodLevelRate = NumberUtil.decimalFormat("#.##%", NumberUtil.div(goodLevelCount, list.size(), 4));
        serveProviderService.updateScoreById(serveProviderId, score, goodLevelRate);
    }

    /**
     * 评价实体转换为响应对象
     *
     * @param evaluation 评价实体
     * @param withLiked  是否附带当前用户点赞状态
     * @return 评价响应对象
     */
    private EvaluationResDTO toResDTO(Evaluation evaluation, boolean withLiked) {
        EvaluationResDTO evaluationResDTO = new EvaluationResDTO();
        evaluationResDTO.setId(String.valueOf(evaluation.getId()));
        evaluationResDTO.setTargetId(evaluation.getTargetId());
        evaluationResDTO.setRelationId(evaluation.getRelationId());
        evaluationResDTO.setTargetName(evaluation.getTargetName());
        evaluationResDTO.setOwnerId(evaluation.getOwnerId());
        evaluationResDTO.setEvaluatorId(evaluation.getEvaluatorId());

        EvaluationResDTO.Person person = new EvaluationResDTO.Person();
        person.setNickName(ObjectUtil.equal(1, evaluation.getIsAnonymous()) ? ANONYMOUS_NICKNAME : evaluation.getEvaluatorName());
        person.setAvatar(ObjectUtil.equal(1, evaluation.getIsAnonymous()) ? null : evaluation.getEvaluatorAvatar());
        person.setIsAnonymous(evaluation.getIsAnonymous());
        evaluationResDTO.setEvaluatorInfo(person);

        evaluationResDTO.setScoreArray(parseScoreArray(evaluation.getScoreArray()));
        evaluationResDTO.setTotalScore(evaluation.getTotalScore());
        evaluationResDTO.setScoreLevel(evaluation.getScoreLevel());
        evaluationResDTO.setContent(evaluation.getContent());
        evaluationResDTO.setPictureArray(StrUtil.isBlank(evaluation.getPictureArray()) ? null : evaluation.getPictureArray().split(","));
        evaluationResDTO.setAppendContent(evaluation.getAppendContent());
        evaluationResDTO.setAppendPictureArray(StrUtil.isBlank(evaluation.getAppendPictureArray()) ? null : evaluation.getAppendPictureArray().split(","));
        evaluationResDTO.setAppendTime(ObjectUtil.isNull(evaluation.getAppendTime()) ? null : DateUtil.date(evaluation.getAppendTime()));
        evaluationResDTO.setReplyContent(evaluation.getReplyContent());
        evaluationResDTO.setReplyTime(ObjectUtil.isNull(evaluation.getReplyTime()) ? null : DateUtil.date(evaluation.getReplyTime()));
        evaluationResDTO.setReplyBy(evaluation.getReplyBy());
        evaluationResDTO.setAuditStatus(evaluation.getAuditStatus());
        evaluationResDTO.setAuditBy(evaluation.getAuditBy());
        evaluationResDTO.setAuditTime(ObjectUtil.isNull(evaluation.getAuditTime()) ? null : DateUtil.date(evaluation.getAuditTime()));
        evaluationResDTO.setAuditRemark(evaluation.getAuditRemark());
        evaluationResDTO.setIsTop(0);

        EvaluationResDTO.HotIndexStatistics statistics = new EvaluationResDTO.HotIndexStatistics();
        statistics.setLikeNumber(evaluation.getLikeNumber());
        statistics.setReplyNumber(evaluation.getReplyNumber());
        statistics.setQualityScore(0);
        evaluationResDTO.setStatistics(statistics);
        //热度值简化为点赞数
        evaluationResDTO.setHotScore(evaluation.getLikeNumber());

        evaluationResDTO.setCreateTime(DateUtil.date(evaluation.getCreateTime()));
        evaluationResDTO.setUpdateTime(DateUtil.date(evaluation.getUpdateTime()));
        evaluationResDTO.setIsLiked(withLiked && isLiked(evaluation.getId()));
        return evaluationResDTO;
    }

    /**
     * 解析评分项JSON
     *
     * @param scoreArray 评分项JSON
     * @return 评分项列表
     */
    private EvaluationResDTO.ScoreItem[] parseScoreArray(String scoreArray) {
        if (StrUtil.isBlank(scoreArray)) {
            return null;
        }
        List<ScoreItem> itemList = JSONUtil.parseArray(scoreArray).toList(ScoreItem.class);
        EvaluationResDTO.ScoreItem[] result = new EvaluationResDTO.ScoreItem[itemList.size()];
        for (int i = 0; i < itemList.size(); i++) {
            ScoreItem item = itemList.get(i);
            EvaluationResDTO.ScoreItem scoreItem = new EvaluationResDTO.ScoreItem();
            scoreItem.setItemName(item.getItemName());
            scoreItem.setScore(item.getScore());
            result[i] = scoreItem;
        }
        return result;
    }

    /**
     * 评价实体列表转换为评价+订单响应对象列表
     *
     * @param records 评价实体列表
     * @return 评价+订单响应对象列表
     */
    private List<EvaluationAndOrdersResDTO> toAndOrdersResDTOList(List<Evaluation> records) {
        if (CollUtil.isEmpty(records)) {
            return Collections.emptyList();
        }
        //筛选出订单id，批量查询订单详情
        List<Long> orderIds = records.stream()
                .map(e -> Long.valueOf(e.getRelationId())).distinct().collect(Collectors.toList());
        List<OrderResDTO> orderResDTOList = ordersApi.queryByIds(orderIds);
        Map<Long, OrderResDTO> ordersMap = orderResDTOList.stream()
                .collect(Collectors.toMap(OrderResDTO::getId, o -> o));

        return records.stream().map(e -> {
            EvaluationAndOrdersResDTO dto = new EvaluationAndOrdersResDTO();
            dto.setId(String.valueOf(e.getId()));
            dto.setTargetId(e.getTargetId());
            dto.setRelationId(e.getRelationId());
            dto.setTargetName(e.getTargetName());
            dto.setEvaluatorId(e.getEvaluatorId());

            EvaluationAndOrdersResDTO.Person person = new EvaluationAndOrdersResDTO.Person();
            person.setNickName(ObjectUtil.equal(1, e.getIsAnonymous()) ? ANONYMOUS_NICKNAME : e.getEvaluatorName());
            person.setAvatar(ObjectUtil.equal(1, e.getIsAnonymous()) ? null : e.getEvaluatorAvatar());
            person.setIsAnonymous(e.getIsAnonymous());
            dto.setEvaluatorInfo(person);

            dto.setTotalScore(e.getTotalScore());
            dto.setScoreLevel(e.getScoreLevel());
            dto.setAuditStatus(e.getAuditStatus());
            dto.setAuditRemark(e.getAuditRemark());
            dto.setContent(e.getContent());
            dto.setPictureArray(StrUtil.isBlank(e.getPictureArray()) ? null : e.getPictureArray().split(","));
            dto.setAppendContent(e.getAppendContent());
            dto.setAppendPictureArray(StrUtil.isBlank(e.getAppendPictureArray()) ? null : e.getAppendPictureArray().split(","));
            dto.setAppendTime(ObjectUtil.isNull(e.getAppendTime()) ? null : DateUtil.date(e.getAppendTime()));
            dto.setCreateTime(DateUtil.date(e.getCreateTime()));
            dto.setUpdateTime(DateUtil.date(e.getUpdateTime()));
            dto.setIsLiked(isLiked(e.getId()));

            OrderResDTO orderResDTO = ordersMap.get(Long.valueOf(e.getRelationId()));
            if (null != orderResDTO) {
                dto.setServeStartTime(orderResDTO.getServeStartTime());
                dto.setServeAddress(orderResDTO.getServeAddress());
                dto.setServeItemImg(orderResDTO.getServeItemImg());
            }
            return dto;
        }).collect(Collectors.toList());
    }

    /**
     * 当前用户是否已点赞
     *
     * @param evaluationId 评价id
     * @return 是否已点赞
     */
    private boolean isLiked(Long evaluationId) {
        Long currentUserId = UserContext.currentUserId();
        if (null == currentUserId) {
            return false;
        }
        Long count = evaluationLikeMapper.selectCount(Wrappers.lambdaQuery(EvaluationLike.class)
                .eq(EvaluationLike::getEvaluationId, String.valueOf(evaluationId))
                .eq(EvaluationLike::getUserId, String.valueOf(currentUserId)));
        return count > 0;
    }

    /**
     * 服务项评价类型id
     *
     * @return 评价类型id
     */
    private String serveItemTargetTypeId() {
        return evaluationProperties.getServeItem().getTargetTypeId();
    }

    /**
     * 师傅/机构评价类型id
     *
     * @return 评价类型id
     */
    private String serveProviderTargetTypeId() {
        return evaluationProperties.getServeProvider().getTargetTypeId();
    }
}
