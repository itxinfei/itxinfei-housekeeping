package com.itxinfei.housekeeping.customer.model.dto.response;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



import java.time.LocalDateTime;



/**

 * 机构下属服务人员简略响应数据

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/7/18 20:45

 **/

@Data

@Schema(description = "机构下属服务人员简略响应数据")

public class InstitutionStaffSimpleResDTO {

    /**

     * 服务人员id

     */

    @Schema(description = "服务人员id")

    private Long id;



    /**

     * 名称

     */

    @Schema(description = "名称")

    private String name;

}

