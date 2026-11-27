package com.xinfei.market.service;

import com.xinfei.common.model.PageResult;
import com.xinfei.market.model.domain.CouponUseBack;
import com.xinfei.market.model.dto.request.CouponUseBackPageQueryReqDTO;
import com.xinfei.market.model.dto.response.CouponUseBackResDTO;
import com.baomidou.mybatisplus.spring.service.IService;

/**
 * <p>
 * 优惠券使用回退记录 服务类
 * </p>
 *
 * @author itxinfei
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
