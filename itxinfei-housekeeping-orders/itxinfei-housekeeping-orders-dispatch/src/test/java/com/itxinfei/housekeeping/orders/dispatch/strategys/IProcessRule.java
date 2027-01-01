package com.itxinfei.housekeeping.orders.dispatch.strategys;

import com.itxinfei.housekeeping.orders.dispatch.model.dto.ServeProviderDTO;
import com.itxinfei.housekeeping.orders.dispatch.rules.IDispatchRule;
import lombok.Builder;
import lombok.ToString;

import java.util.List;

/**
 * @author itxinfei（心飞为你飞）
 * @version 1.0
 * @description TODO
 * @date 2023/11/24 5:56
 */
public interface IProcessRule {

    /**
     * 根据派单规则过滤服务人员
     * @param serveProviderDTOS
     * @return
     */
    List<ServeProviderDTO> filter(List<ServeProviderDTO> serveProviderDTOS);

    /**
     * 获取下一级规则
     *
     * @return
     */
    IProcessRule next();
}
