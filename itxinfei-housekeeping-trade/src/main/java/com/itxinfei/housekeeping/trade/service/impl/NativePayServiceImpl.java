package com.itxinfei.housekeeping.trade.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.exceptions.ExceptionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.itxinfei.housekeeping.api.trade.dto.response.NativePayResDTO;
import com.itxinfei.housekeeping.api.trade.enums.PayChannelEnum;
import com.itxinfei.housekeeping.common.constants.ErrorInfo;
import com.itxinfei.housekeeping.common.expcetions.CommonException;
import com.itxinfei.housekeeping.trade.constant.Constants;
import com.itxinfei.housekeeping.trade.constant.TradingCacheConstant;
import com.itxinfei.housekeeping.trade.constant.TradingConstant;
import com.itxinfei.housekeeping.trade.enums.TradingEnum;
import com.itxinfei.housekeeping.trade.enums.TradingStateEnum;
import com.itxinfei.housekeeping.trade.handler.BasicPayHandler;
import com.itxinfei.housekeeping.trade.handler.BeforePayHandler;
import com.itxinfei.housekeeping.trade.handler.HandlerFactory;
import com.itxinfei.housekeeping.trade.handler.NativePayHandler;
import com.itxinfei.housekeeping.trade.model.domain.Trading;
import com.itxinfei.housekeeping.trade.service.BasicPayService;
import com.itxinfei.housekeeping.trade.service.NativePayService;
import com.itxinfei.housekeeping.trade.service.PayChannelService;
import com.itxinfei.housekeeping.trade.service.QRCodeService;
import com.itxinfei.housekeeping.trade.service.TradingService;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Native支付方式Face接口：商户生成二维码，用户扫描支付
 *
 * @author itxinfei（心飞为你飞）
 */
@Service
@Slf4j
public class NativePayServiceImpl implements NativePayService {

    @Resource
    private RedissonClient redissonClient;
    @Resource
    private TradingService tradingService;
    @Resource
    private BeforePayHandler beforePayHandler;
    @Resource
    private QRCodeService qrCodeService;
    @Resource
    private BasicPayService basicPayService;
    @Resource
    private PayChannelService payChannelService;
    /**
     * 切换支付渠道自动关单
     * @param tradingChannel 要切换的目标支付渠道
     * @param productAppId 业务系统标识
     * @param productOrderNo 业务订单号
     */
    private void changeChannelAndCloseTrading(String productAppId,Long productOrderNo,String tradingChannel){
        //根据订单号查询交易单
        List<Trading> yjsTradByProductOrderNo = tradingService.queryByProductOrder(productAppId,productOrderNo);

        yjsTradByProductOrderNo.forEach(v->{
            //与目标支付渠道不同的渠道且支付中的进行关单
            if(ObjectUtil.notEqual(v.getTradingChannel(),tradingChannel) &&
                v.getTradingState().equals(TradingStateEnum.FKZ)){
                //关单
                Boolean result = basicPayService.closeTrading(v.getTradingOrderNo());
                log.info("业务系统:{},业务订单:{},切换交易订单:{}的支付渠道为:{},关闭其它支付渠道:{}",productAppId,productOrderNo,v.getTradingOrderNo(),tradingChannel,v.getTradingChannel());
            }
        });

    }

    @Override
    public Trading createDownLineTrading(boolean changeChannel,Trading tradingEntity) {
        //获取付款中的记录
        Trading trading = tradingService.queryDuringTrading(tradingEntity.getProductAppId(),tradingEntity.getProductOrderNo(), tradingEntity.getTradingChannel());
        //如果切换二维码需要查询其它支付渠道付款中的交易单进行退款操作
        if(changeChannel){
            changeChannelAndCloseTrading(tradingEntity.getProductAppId(),tradingEntity.getProductOrderNo(),tradingEntity.getTradingChannel());
        }
        //付款中的记录直接返回无需生成二维码
        if (ObjectUtil.isNotNull(trading)){
            return trading;
        }
        // 渠道必须处于启用状态：pay_channel 只是渠道台账，不加这道校验的话，
        // 前端把某渠道下掉之后，任何直连接口换个 tradingChannel 就能继续用它下单
        if (this.payChannelService.findByEnterpriseId(tradingEntity.getEnterpriseId(),
                tradingEntity.getTradingChannel()) == null) {
            throw new CommonException(ErrorInfo.Code.TRADE_FAILED, StrUtil.format(
                    "支付渠道未启用：{}（企业 {}），请先在 pay_channel 配置并置 enable_flag=YES",
                    tradingEntity.getTradingChannel(), tradingEntity.getEnterpriseId()));
        }
        //交易前置处理：检测交易单参数
        beforePayHandler.checkCreateTrading(tradingEntity);

        tradingEntity.setTradingType(TradingConstant.TRADING_TYPE_FK);
        tradingEntity.setEnableFlag(Constants.YES);

        //对交易订单加锁
        Long productOrderNo = tradingEntity.getProductOrderNo();
        String key = TradingCacheConstant.CREATE_PAY + productOrderNo;
        RLock lock = redissonClient.getFairLock(key);
        try {
            //获取锁
            if (lock.tryLock(TradingCacheConstant.REDIS_WAIT_TIME, TimeUnit.SECONDS)) {
                //交易前置处理：幂等性处理
//                this.beforePayHandler.idempotentCreateTrading(tradingEntity);

                //&#x8C03;&#x7528;&#x4E0D;&#x540C;&#x7684;&#x652F;&#x4ED8;&#x6E20;&#x9053;&#x8FDB;&#x884C;&#x5904;&#x7406;
                PayChannelEnum payChannel = PayChannelEnum.valueOf(tradingEntity.getTradingChannel());
                NativePayHandler nativePayHandler = HandlerFactory.get(payChannel, NativePayHandler.class);
                nativePayHandler.createDownLineTrading(tradingEntity);

                //生成统一收款二维码；线下收款没有二维码，qrCode 留空由运营在后台确认到账
                //Antom 托管收银台(CKP)返回的是收款台 URL，由 handler 直接写进 qrCode，这里不再生成二维码图
                if (ObjectUtil.notEqual(PayChannelEnum.OFFLINE, payChannel)
                        && ObjectUtil.notEqual(PayChannelEnum.ANTOM, payChannel)) {
                    String placeOrderMsg = tradingEntity.getPlaceOrderMsg();
                    String qrCode = this.qrCodeService.generate(placeOrderMsg, payChannel);
                    tradingEntity.setQrCode(qrCode);
                }
                //指定交易状态为付款中
                tradingEntity.setTradingState(TradingStateEnum.FKZ);
                //新增交易数据
                boolean flag = this.tradingService.save(tradingEntity);
                if (!flag) {
                    throw new CommonException(ErrorInfo.Code.TRADE_FAILED, TradingEnum.SAVE_OR_UPDATE_FAIL.getValue());
                }

                return tradingEntity;
            }
            throw new CommonException(ErrorInfo.Code.TRADE_FAILED, TradingEnum.NATIVE_PAY_FAIL.getValue());
        } catch (CommonException e) {
            throw e;
        } catch (Exception e) {
            log.error("统一收单线下交易预创建异常:{}", ExceptionUtil.stacktraceToString(e));
            throw new CommonException(ErrorInfo.Code.TRADE_FAILED, TradingEnum.NATIVE_PAY_FAIL.getValue());
        } finally {
            lock.unlock();
        }
    }

}
