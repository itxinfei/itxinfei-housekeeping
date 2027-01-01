package com.itxinfei.housekeeping.customer.model.dto.response;



import com.itxinfei.housekeeping.customer.model.dto.ServeSkillSimpleDTO;

import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



import java.time.LocalDateTime;

import java.util.List;



/**

 * 服务人员/机构基本信息

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/9/6 16:32

 **/

@Data

@Schema(description = "服务人员/机构基本信息")

public class ServeProviderBasicInformationResDTO {

    /**

     * 服务人员/机构id

     */

    @Schema(description = "服务人员/机构id")

    private Long id;



    /**

     * 类型，2：服务人员，3：服务机构

     */

    @Schema(description = "类型，2：服务人员，3：服务机构")

    private Integer type;



    /**

     * 名称

     */

    @Schema(description = "名称")

    private String name;



    /**

     * 账号

     */

    @Schema(description = "账号")

    private String phone;



    @Schema(description = "服务技能简略信息")

    private List<ServeSkillSimpleDTO> serveSkillSimpleList;



    /**

     * 服务分类

     */

    @Schema(description = "服务分类")

    private String serveTypes;



    /**

     * 服务技能

     */

    @Schema(description = "服务技能")

    private String serveSkills;



    /**

     * 城市名称

     */

    @Schema(description = "城市名称")

    private String cityName;



    /**

     * 意向单范围

     */

    @Schema(description = "意向接单范围")

    private String intentionScope;



    /**

     * 是否可以接单，0：关闭接单，1：开启接单

     */

    @Schema(description = "是否可以接单，0：关闭接单，1：开启接单")

    private Integer canPickUp;



    /**

     * 状态，0：正常，1：冻结

     */

    @Schema(description = "状态，0：正常，1：冻结")

    private Integer status;



    /**

     * 综合评分

     */

    @Schema(description = "综合评分")

    private Double score;



    /**

     * 认证时间

     */

    @Schema(description = "认证时间")

    private LocalDateTime certificationTime;

}

