package com.itxinfei.housekeeping.foundations.model.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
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
 * 系统配置（参数中心主表，需求文档 13 §6.1）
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
@TableName("sys_config")
public class SysConfig implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 配置键，如 order.pay.timeoutMinutes
     */
    private String configKey;

    /**
     * 范围类型：GLOBAL/CITY/OBJECT/CHANNEL
     */
    private String scopeType;

    /**
     * 范围值：城市码/对象id/渠道码，GLOBAL 为空
     */
    private String scopeValue;

    /**
     * 当前值（字符串存储，按 valueType 解析）
     */
    private String value;

    /**
     * 值类型：INT/DECIMAL/BOOL/ENUM/STRING/JSON
     */
    private String valueType;

    /**
     * 平台默认值
     */
    private String defaultValue;

    /**
     * 最小值（数值类）
     */
    private String minValue;

    /**
     * 最大值（数值类）
     */
    private String maxValue;

    /**
     * 枚举可选值（JSON 数组）
     */
    private String enumOptions;

    /**
     * 单位（分钟/km/元/次等）
     */
    private String unit;

    /**
     * 中文名
     */
    private String nameCn;

    /**
     * 说明
     */
    private String description;

    /**
     * 影响面说明
     */
    private String impact;

    /**
     * 是否敏感：0否 1是（不回显明文，仅超管可改）
     * <p>SENSITIVE 是 MySQL 8.x 保留字，列名必须反引号包裹，否则 INSERT 报语法错误</p>
     */
    @TableField("`sensitive`")
    private Boolean sensitive;

    /**
     * 状态：1生效 0停用
     */
    private Integer status;

    private Long updateBy;

    private LocalDateTime updateTime;

    private LocalDateTime createTime;
}
