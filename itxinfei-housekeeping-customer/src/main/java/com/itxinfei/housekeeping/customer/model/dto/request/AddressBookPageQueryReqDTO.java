package com.itxinfei.housekeeping.customer.model.dto.request;



import com.itxinfei.housekeeping.common.model.dto.PageQueryDTO;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Data;



/**

 * <p>

 * 地址薄分页查询请求

 * </p>

 *

 * @author itxinfei（心飞为你飞）

 * @since 2023-07-06

 */

@Data

@Schema(description = "地址薄分页查询请求")

public class AddressBookPageQueryReqDTO extends PageQueryDTO {

}

