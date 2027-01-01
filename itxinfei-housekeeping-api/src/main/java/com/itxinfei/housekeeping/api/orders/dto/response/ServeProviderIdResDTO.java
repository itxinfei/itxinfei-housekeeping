package com.itxinfei.housekeeping.api.orders.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 服务人员/机构主体信息（S4-A5 退款扣回定位结算主体用）。
 *
 * @author itxinfei（心飞为你飞）
 * @create 2023/9/11 19:19
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ServeProviderIdResDTO {

    /**
     * 服务人员/机构id
     */
    private Long serveProviderId;

    /**
     * 主体类型：2 个体 / 3 机构
     */
    private Integer serveProviderType;

    /**
     * 城市编码
     */
    private String cityCode;

    public ServeProviderIdResDTO(Long serveProviderId) {
        this.serveProviderId = serveProviderId;
    }
}
