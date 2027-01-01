package com.itxinfei.housekeeping.trade.service.impl;



import cn.hutool.core.bean.BeanUtil;

import cn.hutool.core.collection.CollectionUtil;

import cn.hutool.core.util.NumberUtil;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;

import com.itxinfei.housekeeping.api.trade.enums.PayChannelEnum;

import com.itxinfei.housekeeping.trade.constant.Constants;

import com.itxinfei.housekeeping.trade.enums.TradingStateEnum;

import com.itxinfei.housekeeping.trade.mapper.TradingMapper;

import com.itxinfei.housekeeping.trade.model.domain.Trading;

import com.itxinfei.housekeeping.trade.model.dto.TradingDTO;

import com.itxinfei.housekeeping.trade.service.BasicPayService;

import com.itxinfei.housekeeping.trade.service.TradingService;

import io.swagger.v3.oas.annotations.media.Schema;

import org.springframework.stereotype.Service;



import jakarta.annotation.Resource;

import java.time.LocalDateTime;
import java.util.List;



/**

 * @author itxinfei（心飞为你飞）

 * @Description：交易订单表 服务实现类

 */

@Service

public class TradingServiceImpl extends ServiceImpl<TradingMapper, Trading> implements TradingService {

    @Resource

    private BasicPayService basicPayService;

    @Override

    public Trading findTradByTradingOrderNo(Long tradingOrderNo) {

        LambdaQueryWrapper<Trading> queryWrapper = new LambdaQueryWrapper<>();

        queryWrapper.eq(Trading::getTradingOrderNo, tradingOrderNo);

        Trading one = super.getOne(queryWrapper);

        return one;

    }







    @Override

    public List<Trading> findListByTradingState(TradingStateEnum tradingState, Integer count) {

        count = NumberUtil.max(count, 10);

        LambdaQueryWrapper<Trading> queryWrapper = new LambdaQueryWrapper<>();

        queryWrapper.eq(Trading::getTradingState, tradingState)

                .eq(Trading::getEnableFlag, Constants.YES)

                .orderByAsc(Trading::getCreateTime);
        // 不用 last("LIMIT N")：与全局分页拦截器叠加成非法 SQL（见 05 清单 P1-3）；条数限制改由内存截断
        return list(queryWrapper).stream().limit(count).toList();

    }



    /**

     * 根据订单id和支付方式查询付款中的交易单

     *

     * @param productOrderNo 订单号

     * @param tradingChannel 支付渠道代码

     * @return 交易单

     */

    @Override

    public Trading queryDuringTrading(String productAppId,Long productOrderNo, String tradingChannel){

        LambdaQueryWrapper<Trading> queryWrapper = new LambdaQueryWrapper<>();

        queryWrapper.eq(Trading::getProductOrderNo, productOrderNo)

                .eq(Trading::getProductAppId,productAppId)

                .eq(Trading::getTradingState,TradingStateEnum.FKZ)

                .eq(Trading::getTradingChannel, tradingChannel);

        List<Trading> list = list(queryWrapper);

        Trading trading = CollectionUtil.getFirst(list);

        return trading;

    }

    /**

     * 根据订单id查询交易单

     *

     * @param productOrderNo 订单号

     * @return 交易单

     */

    @Override

    public List<Trading> queryByProductOrder(String productAppId,Long productOrderNo){

        LambdaQueryWrapper<Trading> queryWrapper = new LambdaQueryWrapper<>();

        queryWrapper.eq(Trading::getProductOrderNo, productOrderNo)

                .eq(Trading::getProductAppId, productAppId);

        return list(queryWrapper);

    }

    /**

     * 根据订单id查询已付款的交易单

     *

     * @param productOrderNo 订单id

     * @return 交易单

     */

    @Override

    public Trading findFinishedTrading(String productAppId,Long productOrderNo){

        LambdaQueryWrapper<Trading> queryWrapper = new LambdaQueryWrapper<>();

        queryWrapper.eq(Trading::getProductOrderNo, productOrderNo)

                .eq(Trading::getProductAppId,productAppId)

                .eq(Trading::getTradingState,TradingStateEnum.YJS);

        List<Trading> list = list(queryWrapper);

        Trading first = CollectionUtil.getFirst(list);

        return first;

    }

    @Override
    public List<Trading> findListByStateAndCreateTime(TradingStateEnum tradingState, LocalDateTime start, LocalDateTime end, Integer count) {
        count = NumberUtil.max(count, 10);
        LambdaQueryWrapper<Trading> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Trading::getTradingState, tradingState)
                .eq(Trading::getEnableFlag, Constants.YES)
                .ge(Trading::getCreateTime, start)
                .lt(Trading::getCreateTime, end)
                .orderByAsc(Trading::getCreateTime);
        // 不用 last("LIMIT N")：与全局分页拦截器叠加成非法 SQL（见 05 清单 P1-3）；条数限制改由内存截断
        return list(queryWrapper).stream().limit(count).toList();
    }

}

