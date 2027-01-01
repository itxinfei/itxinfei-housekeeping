package com.itxinfei.housekeeping.customer.model.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 准入材料（S4-B1，GAP-SET 准入升级）。
 *
 * <p>逐项承载证件/健康证/无犯罪承诺/技能证书/培训合格；审核状态、有效期、驳回原因独立落库，
 * 不把材料过期写成账号冻结（能力级，见施工单 §8.2）。</p>
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("provider_cert_material")
public class ProviderCertMaterial implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 服务人员/机构id
     */
    private Long providerId;

    /**
     * 主体类型：2 个体 3 机构
     */
    private Integer providerType;

    /**
     * 材料类型：1身份证 2健康证 3无犯罪承诺 4技能证书 5培训/考试合格
     */
    private Integer certType;

    /**
     * 证件编号
     */
    private String certNo;

    /**
     * 材料文件 OSS key/URL
     */
    private String fileKey;

    /**
     * 生效日期
     */
    private LocalDate validFrom;

    /**
     * 失效日期，NULL 表示长期有效
     */
    private LocalDate expireAt;

    /**
     * 审核状态：0待审 1通过 2驳回
     */
    private Integer verifyStatus;

    /**
     * 审核人
     */
    private String verifyBy;

    /**
     * 审核时间
     */
    private LocalDateTime verifyAt;

    /**
     * 驳回原因
     */
    private String rejectReason;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
