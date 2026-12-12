package com.itxinfei.housekeeping.market.model.dto.request;



import com.itxinfei.housekeeping.common.expcetions.BadRequestException;

import com.itxinfei.housekeeping.common.utils.DateUtils;

import com.itxinfei.housekeeping.common.utils.ObjectUtils;

import com.itxinfei.housekeeping.market.enums.ActivityTypeEnum;

import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;

import org.springframework.validation.annotation.Validated;


import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

import java.time.LocalDateTime;



@Data

@Schema(description = "活动保存请求模型")

@Validated

public class ActivitySaveReqDTO {

    @Schema(description = "活动id,新增时不填，修改时必填")

    private Long id;


    @Schema(description = "活动名称", requiredMode = Schema.RequiredMode.REQUIRED)

    @Size(max = 20, message = "活动名称超出20个字符无法输入")

    @NotBlank(message = "活动名称为空，请输入活动名称")

    private String name;


    @Schema(description = "优惠券类型，1：满减，2：折扣", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "优惠券类型不能为空")
    private Integer type;

    @Schema(description = "满减限额，0：表示无门槛，其他值：最低消费金额")

    @Min(value = 0, message = "满额限制请输入大于/等于 0的整数")

    private BigDecimal amountCondition;


    @Schema(description = "折扣率，折扣类型的折扣率，例如：8,打8折, type为2时必填")

    private Integer discountRate;


    @Schema(description = "优惠金额，满减或无门槛的优惠金额", requiredMode = Schema.RequiredMode.REQUIRED)

    private BigDecimal discountAmount;


    @Schema(description = "发放开始时间", requiredMode = Schema.RequiredMode.REQUIRED)

    @NotNull(message = "发放时间为空，请输入发放时间")

    private LocalDateTime distributeStartTime;

    @NotNull(message = "发放时间为空，请输入发放时间")

    @Schema(description = "发放结束时间", requiredMode = Schema.RequiredMode.REQUIRED)

    private LocalDateTime distributeEndTime;


    @Schema(description = "发放数量，0：表示无限量，其他正数表示最大发放量")
    @Min(value = 0, message = "发放数量不能为负数")
    private Integer totalNum = 0;


    @Schema(description = "有效期天数", requiredMode = Schema.RequiredMode.REQUIRED)

    @NotNull(message = "使用期限请输入大于0的整数")

    @Min(value = 1, message = "使用期限请输入大于0的整数")

    private Integer validityDays;


    @Schema(description = "适用城市编码列表，空=全城通用")

    private java.util.List<String> cityCodes;


    @Schema(description = "适用服务项id列表，空=全服务项通用")

    private java.util.List<Long> serveItemIds;

    @Schema(description = "活动来源：1平台（默认）、2机构；机构活动将作为机构券参与结算分摊")

    private Integer sourceType;

    @Schema(description = "发行机构id（sourceType=2 时必填）")

    private Long institutionId;


    public void check() {

        if (ObjectUtils.isNull(type)) {
            throw new BadRequestException("优惠券类型不存在");
        }
        if(ActivityTypeEnum.AMOUNT_DISCOUNT.equals(type)) {

            // 满减

            //discountAmount字段不能为空，且值为正数

            if(ObjectUtils.isNull(discountAmount)) {

                throw new BadRequestException("折扣金额为空，请输入折扣金额");

            }else if(discountAmount.compareTo(BigDecimal.ZERO) <= 0){

                throw new BadRequestException("折扣金额请输入大于0的整数");

            }
            // 有门槛时，优惠金额不得大于门槛金额（否则出现"满 50 减 100"）
            if (ObjectUtils.isNotNull(amountCondition) && amountCondition.compareTo(BigDecimal.ZERO) > 0
                    && discountAmount.compareTo(amountCondition) > 0) {
                throw new BadRequestException("优惠金额不能大于门槛金额");
            }

        }else if(ActivityTypeEnum.RATE_DISCOUNT.equals(type)) {

            // 折扣

            if(ObjectUtils.isNull(discountRate)) {

                throw new BadRequestException("折扣比例为空，请输入折扣比例");

            }else if(discountRate.compareTo(0) <= 0 || discountRate.compareTo(100) > 0) {

                throw new BadRequestException("折扣比例请输入大于0，小于等于100的整数");

            }

        }else {

            throw new BadRequestException("优惠券类型不存在");

        }

        // 发放时间
        if (ObjectUtils.isNull(distributeStartTime) || ObjectUtils.isNull(distributeEndTime)) {
            throw new BadRequestException("发放时间为空，请输入发放时间");
        }

        if(distributeStartTime.isAfter(distributeEndTime)){

            throw new BadRequestException("发放结束时间不能早于发放开始时间");

        }

        if(distributeStartTime.isBefore(DateUtils.now())) {

            throw new BadRequestException("发放开始时间不能早于当前时间");

        }

        // 机构活动必须指定发行机构，否则券无法定责分摊
        if (ObjectUtils.isNotNull(sourceType) && sourceType == 2 && ObjectUtils.isNull(institutionId)) {
            throw new BadRequestException("机构活动必须指定发行机构");
        }

    }


}

