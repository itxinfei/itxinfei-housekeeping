package com.xinfei.trade.controller.inner;



import cn.hutool.core.bean.BeanUtil;

import com.xinfei.api.trade.RefundRecordApi;

import com.xinfei.api.trade.dto.response.ExecutionResultResDTO;

import com.xinfei.trade.model.domain.RefundRecord;

import com.xinfei.trade.service.BasicPayService;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Parameter;

import io.swagger.v3.oas.annotations.Parameters;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.PostMapping;

import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.web.bind.annotation.RestController;



import jakarta.annotation.Resource;

import java.math.BigDecimal;



/**

 * 基础支付控制器

 *

 * @author itxinfei

 */

@RequestMapping("/inner/refund-record")

@RestController("innerRefundRecordController")

@Tag(name = "内部接口 - 退款")

public class RefundRecordController implements RefundRecordApi {



    @Resource

    private BasicPayService basicPayService;



    /***

     * 统一收单交易退款接口

     * 当交易发生之后一段时间内，由于买家或者卖家的原因需要退款时，卖家可以通过退款接口将支付款退还给买家，

     * 将在收到退款请求并且验证成功之后，按照退款规则将支付款按原路退到买家帐号上。

     * @param tradingOrderNo 交易单号

     * @param refundAmount 退款金额

     * @return

     */

    @Override

    @PostMapping("refund")

    @Operation(summary = "统一收单交易退款", description = "统一收单交易退款")

    @Parameters({@Parameter(name = "tradingOrderNo", description = "交易单号", required = true), @Parameter(name = "refundAmount", description = "退款金额", required = true)})

    public ExecutionResultResDTO refundTrading(@RequestParam("tradingOrderNo") Long tradingOrderNo,

                                               @RequestParam("refundAmount") BigDecimal refundAmount) {

        RefundRecord refundRecord = this.basicPayService.refundTrading(tradingOrderNo, refundAmount);

        return BeanUtil.toBean(refundRecord,ExecutionResultResDTO.class);

    }

}

