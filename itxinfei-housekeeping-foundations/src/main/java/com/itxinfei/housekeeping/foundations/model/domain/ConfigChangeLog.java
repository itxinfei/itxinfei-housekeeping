package com.itxinfei.housekeeping.foundations.model.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 配置变更审计日志（需求文档 13 §5.3，保留 2 年，只读不可改）
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-10
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
@TableName("config_change_log")
public class ConfigChangeLog implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 配置键
     */
    private String configKey;

    /**
     * 范围类型
     */
    private String scopeType;

    /**
     * 范围值
     */
    private String scopeValue;

    /**
     * 旧值
     */
    private String oldValue;

    /**
     * 新值
     */
    private String newValue;

    /**
     * 操作人id
     */
    private Long operatorId;

    /**
     * 操作人姓名
     */
    private String operatorName;

    /**
     * 变更原因
     */
    private String reason;

    /**
     * 操作来源ip
     */
    private String clientIp;

    /**
     * 生效时间
     */
    private LocalDateTime effectiveAt;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
