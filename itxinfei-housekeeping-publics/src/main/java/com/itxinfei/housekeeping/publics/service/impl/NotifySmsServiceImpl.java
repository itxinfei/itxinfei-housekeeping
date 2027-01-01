package com.itxinfei.housekeeping.publics.service.impl;

import cn.hutool.json.JSONUtil;
import com.itxinfei.housekeeping.api.publics.dto.request.NotifySmsSendReqDTO;
import com.itxinfei.housekeeping.common.constants.CommonRedisConstants;
import com.itxinfei.housekeeping.common.enums.NotifySmsTypeEnum;
import com.itxinfei.housekeeping.common.expcetions.BadRequestException;
import com.itxinfei.housekeeping.common.utils.StringUtils;
import com.itxinfei.housekeeping.publics.service.INotifySmsService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

/**
 * 通知类短信服务实现。
 *
 * <p>当前为<b>测试假实现</b>：本地按枚举模板渲染文案，写结构化日志并在 Redis 留最近一条记录，
 * 不接真实短信平台；接真实通道时仅替换模板 ID 解析与下发动作（todo: 平台模板管理与回执落库）。</p>
 *
 * @author itxinfei（心飞为你飞）
 */
@Service
@Slf4j
public class NotifySmsServiceImpl implements INotifySmsService {

    /** 中国大陆手机号：1 开头，第二位 3-9，共 11 位 */
    private static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");

    /** 最近一条通知留痕 TTL：7 天 */
    private static final long NOTIFY_TRACE_TTL_SECONDS = 7 * 24 * 3600L;

    @Resource
    private RedisTemplate<String, String> redisTemplate;

    @Override
    public boolean send(NotifySmsSendReqDTO req) {
        String phone = req == null ? null : req.getPhone();
        if (StringUtils.isEmpty(phone) || !PHONE_PATTERN.matcher(phone.trim()).matches()) {
            throw new BadRequestException("请输入正确的手机号");
        }
        NotifySmsTypeEnum type = NotifySmsTypeEnum.codeOf(req.getType());
        if (type == null) {
            throw new BadRequestException("通知类型不合法");
        }

        String content = render(type.getTemplate(), req.getParams());

        // 假通道留痕：结构化日志 + Redis 最近一条（todo: 接真实平台后改落通知记录表与回执）
        log.info("[通知短信-假通道] phone={} type={}({}) content={}", phone, type.getCode(), type.getDesc(), content);
        String trace = JSONUtil.createObj()
                .set("phone", phone)
                .set("type", type.getCode())
                .set("typeDesc", type.getDesc())
                .set("content", content)
                .set("sendTime", LocalDateTime.now().toString())
                .toString();
        redisTemplate.opsForValue().set(
                String.format(CommonRedisConstants.RedisKey.NOTIFY_LAST, phone.trim()),
                trace, NOTIFY_TRACE_TTL_SECONDS, TimeUnit.SECONDS);
        return true;
    }

    /**
     * 模板占位替换：{key} 按变量填充，未提供变量的残留占位清空。
     */
    private String render(String template, Map<String, Object> params) {
        String content = template;
        if (params != null && !params.isEmpty()) {
            for (Map.Entry<String, Object> entry : params.entrySet()) {
                content = content.replace("{" + entry.getKey() + "}",
                        entry.getValue() == null ? "" : String.valueOf(entry.getValue()));
            }
        }
        return content.replaceAll("\\{\\w+}", "");
    }
}
