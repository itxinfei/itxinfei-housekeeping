package com.itxinfei.housekeeping.orders.manager.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.itxinfei.housekeeping.common.model.PageResult;
import com.itxinfei.housekeeping.orders.base.enums.BreachHaviorTypeEnum;
import com.itxinfei.housekeeping.orders.base.model.domain.BreachRecord;
import com.itxinfei.housekeeping.orders.manager.model.dto.request.BreachAggregateReqDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.request.BreachRecordPageQueryReqDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.response.BreachAggregateResDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.response.BreachRecordResDTO;

import java.util.List;

/**
 * <p>
 * 违约记录 服务类
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2023-08-02
 */
public interface IBreachRecordService extends IService<BreachRecord> {


    /**
     * 单独添加违约记录
     *
     * @param breachRecord 违约信息
     */
    void add(BreachRecord breachRecord);


    /**
     * 统计违约记录
     * @param serveProviderId 服务人员或机构id
     * @param breachHaviorTypeEnum 拒单类型
     * @return
     */
    int count(Long serveProviderId, BreachHaviorTypeEnum breachHaviorTypeEnum, int breachDay);

    /**
     * 运营端违约记录分页查询（OP-BRK-001）
     *
     * @param req 查询入参
     * @return 违约记录分页
     */
    PageResult<BreachRecordResDTO> pageQuery(BreachRecordPageQueryReqDTO req);

    /**
     * 运营端违约聚合（OP-BRK-001）：按服务者汇总累计与近 30 天违约次数。
     *
     * @param req 筛选入参
     * @return 违约聚合列表
     */
    List<BreachAggregateResDTO> aggregate(BreachAggregateReqDTO req);

}
