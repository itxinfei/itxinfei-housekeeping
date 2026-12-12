package com.itxinfei.housekeeping.api.foundations.dto.request;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



@Data

@Schema(description = "区域业务设置请求DTO")

public class RegionBusinessSettingReqDTO {

    @Schema(description = "区域id")

    private Long id;

    /**

     * 机构佣金比例

     */

    @Deprecated
    @Schema(description = "机构佣金人员比例（已废弃，见参数中心 commission.institution.rate）")

    private Double institutionStaffCommissionRate;



    /**

     * 服务人员佣金比例

     */

    @Deprecated
    @Schema(description = "服务人员佣金比例（已废弃，见参数中心 commission.staff.rate）")

    private Double serveStaffCommissionRate;



    /**

     * 机构人员服务范围距离

     */

    @Schema(description = "机构人员服务范围距离")

    private Double institutionStaffServeDistance;



    /**

     * 服务人员服务范围距离

     */

    @Schema(description = "服务人员服务范围距离")

    private Double serveStaffServeDistance;



    /**

     * 派单间距时间

     */

    @Schema(description = "抢单转派单时间,单位分钟")

    private Integer dispatchOrdersDuration;



    /**

     * 未接单用户提醒间隔时间

     */

    @Schema(description = "未接单用户提醒间隔时间")

    private Integer noPickUpOrdersWarnDuration;



}

