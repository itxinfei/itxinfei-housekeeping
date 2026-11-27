package com.xinfei.orders.manager.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.xinfei.common.model.PageResult;
import com.xinfei.orders.base.enums.BreachHaviorTypeEnum;
import com.xinfei.orders.base.model.domain.BreachRecord;
import com.xinfei.orders.manager.model.dto.request.BreachRecordPageQueryReqDTO;
import com.xinfei.orders.manager.model.dto.response.BreachRecordResDTO;

/**
 * <p>
 * 违约记录 服务类
 * </p>
 *
 * @author itxinfei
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

}
