package com.itxinfei.housekeeping.customer.model.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 账号注销申请（CU-AUTH-002：注销后 30 天冷静期可撤销）
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("common_user_cancel_apply")
public class CommonUserCancelApply implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.NONE)
    private Long id;

    /**
     * 用户id
     */
    private Long userId;

    /**
     * 申请时昵称快照
     */
    private String nickname;

    /**
     * 申请时手机号快照
     */
    private String phone;

    /**
     * 状态，0：冷静期中，1：已注销，2：已撤销
     */
    private Integer status;

    /**
     * 申请时间
     */
    private LocalDateTime applyTime;

    /**
     * 预计执行时间（申请时间 + 冷静期天数）
     */
    private LocalDateTime executeTime;

    /**
     * 实际完成时间
     */
    private LocalDateTime finishTime;

    /**
     * 是否已删除，0未删除，1已删除
     */
    private Integer isDeleted;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
