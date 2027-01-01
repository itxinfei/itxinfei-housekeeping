package com.itxinfei.housekeeping.trade.config;

import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Antom 调试日志：请求/响应/异步通知按固定格式落 {@code antom_debug.log}，同时打控制台。
 * <p>
 * 格式：{@code [Antom][{timestamp}][{API 或类型}] {body}}；私钥、卡号、CVV 写出前统一打码。
 * 仅开发联调用，上线前把 {@code xinfei.antom.debug-log} 置 false。
 *
 * @author itxinfei（心飞为你飞）
 */
@Slf4j
@Component
public class AntomApiLogger {

    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    private static final String MASK_PATTERN =
            "(?i)(\"(?:cardNo|cvv|cvv2|merchantPrivateKey|privateKey|antomPublicKey)\"\\s*:\\s*\")[^\"]*";

    @Resource
    private AntomPayProperties antomPayProperties;

    /**
     * 出站请求。
     */
    public void request(String api, String body) {
        this.write("request " + api, body);
    }

    /**
     * 出站响应。
     */
    public void response(String api, String body) {
        this.write("response " + api, body);
    }

    /**
     * 入站异步通知。
     */
    public void notify(String api, String body) {
        this.write("notify " + api, body);
    }

    private void write(String tag, String body) {
        if (!Boolean.TRUE.equals(this.antomPayProperties.getDebugLog())) {
            return;
        }
        String line = StrUtil.format("[Antom][{}][{}] {}", LocalDateTime.now().format(TS), tag, this.mask(body));
        log.info(line);
        try {
            Path path = Path.of(StrUtil.blankToDefault(this.antomPayProperties.getDebugLogPath(), "antom_debug.log"));
            Files.writeString(path, line + System.lineSeparator(), StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            log.warn("Antom 调试日志写入失败：{}", e.getMessage());
        }
    }

    private String mask(String body) {
        if (StrUtil.isBlank(body)) {
            return body;
        }
        return body.replaceAll(MASK_PATTERN, "$1***");
    }
}
