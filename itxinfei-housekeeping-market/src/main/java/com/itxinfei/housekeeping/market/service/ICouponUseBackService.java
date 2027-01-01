package com.itxinfei.housekeeping.market.service;

import com.itxinfei.housekeeping.common.model.PageResult;
import com.itxinfei.housekeeping.market.model.domain.CouponUseBack;
import com.itxinfei.housekeeping.market.model.dto.request.CouponUseBackPageQueryReqDTO;
import com.itxinfei.housekeeping.market.model.dto.response.CouponUseBackResDTO;
import com.baomidou.mybatisplus.spring.service.IService;

/**
 * <p>
 * 优惠券使用回退记录 服务类
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2023-09-18
 */
public interface ICouponUseBackService extends IService<CouponUseBack> {

    /**
     * 运营端券回退流水分页查询（OP-CPN-002）
     *
     * @param req 查询入参
     * @return 回退流水分页
     */
    PageResult<CouponUseBackResDTO> pageQuery(CouponUseBackPageQueryReqDTO req);

}
