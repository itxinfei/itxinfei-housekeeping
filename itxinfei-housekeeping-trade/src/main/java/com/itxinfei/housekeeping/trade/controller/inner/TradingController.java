package com.itxinfei.housekeeping.trade.controller.inner;



import cn.hutool.core.bean.BeanUtil;

import cn.hutool.core.util.ObjectUtil;

import com.itxinfei.housekeeping.api.trade.TradingApi;

import com.itxinfei.housekeeping.api.trade.dto.response.TradingResDTO;

import com.itxinfei.housekeeping.trade.model.domain.Trading;

import com.itxinfei.housekeeping.trade.model.dto.TradingDTO;

import com.itxinfei.housekeeping.trade.service.BasicPayService;

import com.itxinfei.housekeeping.trade.service.NotifyService;

import com.itxinfei.housekeeping.trade.service.TradingService;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Parameter;

import io.swagger.v3.oas.annotations.Parameters;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.web.bind.annotation.PostMapping;

import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.web.bind.annotation.RestController;



import jakarta.annotation.Resource;

import java.math.BigDecimal;

import java.util.List;



/**

 * @author itxinfei（心飞为你飞）

 * @version 1.0

 */

@RestController("innerTradingController")

@Tag(name = "内部接口 - 交易单服务")

@RequestMapping("/inner/tradings")

public class TradingController implements TradingApi {



    @Resource

    private TradingService tradingService;

    @Resource

    private BasicPayService basicPayService;

    @Resource

    private NotifyService notifyService;



//    /**

//     * 根据订单号查询已结算交易单

//     *

//     * @param productOrderNo 订单号

//     * @return 交易单数据

//     */

//    @Override

//    @GetMapping("/findYjsTradByProductOrderNo")

//    @ApiOperation(value = "根据订单号查询已结算交易单", notes = "根据业务订单号查询交易单")

//    @ApiImplicitParams({

//            @ApiImplicitParam(name = "productOrderNo", value = "业务订单号", required = true, dataTypeClass = Long.class)

//    })

//    public TradingResDTO findYjsTradByProductOrderNo(@RequestParam("productOrderNo") Long productOrderNo) {

//        List<Trading> yjsTradByProductOrderNo = tradingService.findYjsTradByProductOrderNo(productOrderNo);

//        if(ObjectUtil.isNotEmpty(yjsTradByProductOrderNo)){

//            Trading trading = yjsTradByProductOrderNo.get(0);

//            return BeanUtil.toBean(trading, TradingResDTO.class);

//        }

//        return null;

//    }



//    @Override

//    @GetMapping("/findTradByTradingOrderNo")

//    @ApiOperation(value = "根据交易单号查询交易单", notes = "根据交易单号查询交易单")

//    @ApiImplicitParams({

//            @ApiImplicitParam(name = "tradingOrderNo", value = "交易单号", required = true, dataTypeClass = Long.class)

//    })

//    public TradingResDTO findTradByTradingOrderNo(Long tradingOrderNo) {

//        Trading tradByTradingOrderNo = tradingService.findTradByTradingOrderNo(tradingOrderNo);

//        TradingResDTO tradingResDTO = BeanUtil.toBean(tradByTradingOrderNo, TradingResDTO.class);

//        return tradingResDTO;

//    }



    @Override

    @GetMapping("/findTradResultByTradingOrderNo")

    @Operation(summary = "根据交易单号查询交易单的交易结果", description = "根据交易单号查询交易单的交易结果")

    @Parameters({@Parameter(name = "tradingOrderNo", description = "交易单号", required = true)})

    public TradingResDTO findTradResultByTradingOrderNo(Long tradingOrderNo) {

        TradingDTO tradingDTO = basicPayService.queryTradingResult(tradingOrderNo);

        TradingResDTO tradingResDTO = BeanUtil.toBean(tradingDTO, TradingResDTO.class);

        return tradingResDTO;

    }

    @Override
    @PostMapping("/confirm-offline")
    @Operation(summary = "线下收款确认", description = "现金/对公转账到账后由运营确认，交易单置为已付款并通知订单侧")
    public Boolean confirmOfflinePay(@RequestParam("productOrderNo") Long productOrderNo,
                                     @RequestParam("actualAmount") BigDecimal actualAmount,
                                     @RequestParam(value = "operator", required = false) String operator,
                                     @RequestParam(value = "memo", required = false) String memo) {
        notifyService.confirmOfflinePay(productOrderNo, actualAmount, operator, memo);
        return true;
    }

    @PostMapping("/close")
    @Operation(summary = "关闭交易单",
            description = "业务侧取消订单时调用：内部对渠道发起关单（支付宝/微信真实关单，MOCK/OFFLINE 直接置取消），清空二维码，交易单置 QXDD。已付款或已取消的重复调用按幂等处理")
    @Parameters({@Parameter(name = "tradingOrderNo", description = "交易单号", required = true)})
    public Boolean closeTrading(@RequestParam("tradingOrderNo") Long tradingOrderNo) {
        return basicPayService.closeTrading(tradingOrderNo);
    }







}

