package com.itxinfei.housekeeping.trade.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.itxinfei.housekeeping.api.trade.enums.PayChannelEnum;
import com.itxinfei.housekeeping.trade.enums.TradingStateEnum;
import com.itxinfei.housekeeping.trade.model.domain.Trading;
import com.itxinfei.housekeeping.trade.model.dto.TradingDTO;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @Description：交易订单表 服务类
 */
public interface TradingService extends IService<Trading> {

    /***
     * 按交易单号查询交易单
     *
     * @param tradingOrderNo 交易单号
     * @return 交易单数据
     */
    Trading findTradByTradingOrderNo(Long tradingOrderNo);



    /***
     * 按交易状态查询交易单，按照时间正序排序
     * @param tradingState 状态
     * @param count 查询数量，默认查询10条
     * @return 交易单数据列表
     */
    List<Trading> findListByTradingState(TradingStateEnum tradingState, Integer count);


    /**
     * 根据订单id和支付方式查询付款中的交易单
     * @param productAppId 业务系统标识
     * @param productOrderNo 订单号
     * @param tradingChannel 支付渠道代码
     * @return 交易单
     */
    Trading queryDuringTrading(String productAppId,Long productOrderNo, String tradingChannel);

    /**
     * 根据订单id查询交易单
     *
     * @param productAppId 业务系统标识
     * @param productOrderNo 订单号
     * @return 交易单
     */
    List<Trading> queryByProductOrder(String productAppId,Long productOrderNo);

    /**
     * 根据订单id查询已付款的交易单
     *
     * @param productAppId 业务系统标识
     * @param productOrderNo 订单id
     * @return 交易单
     */
    Trading findFinishedTrading(String productAppId,Long productOrderNo);

    /**
     * 按创建时间区间扫描指定状态的交易单（日终对账用，GAP-PAY-003）
     *
     * @param tradingState 状态
     * @param start 起始创建时间（含）
     * @param end 截止创建时间（不含）
     * @param count 上限
     * @return 交易单列表
     */
    List<Trading> findListByStateAndCreateTime(TradingStateEnum tradingState, LocalDateTime start, LocalDateTime end, Integer count);
}
