package com.itxinfei.housekeeping.trade.controller.inner;



import cn.hutool.core.bean.BeanUtil;

import com.itxinfei.housekeeping.api.trade.RefundRecordApi;

import com.itxinfei.housekeeping.api.trade.dto.response.ExecutionResultResDTO;

import com.itxinfei.housekeeping.trade.model.domain.RefundRecord;

import com.itxinfei.housekeeping.trade.service.BasicPayService;

import com.itxinfei.housekeeping.trade.service.RefundRecordService;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Parameter;

import io.swagger.v3.oas.annotations.Parameters;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.PostMapping;

import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.web.bind.annotation.RestController;



import jakarta.annotation.Resource;

import java.math.BigDecimal;



/**

 * 基础支付控制器

 *

 * @author itxinfei（心飞为你飞）

 */

@RequestMapping("/inner/refund-record")

@RestController("innerRefundRecordController")

@Tag(name = "内部接口 - 退款")

public class RefundRecordController implements RefundRecordApi {



    @Resource

    private BasicPayService basicPayService;

    @Resource

    private RefundRecordService refundRecordService;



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

    /***
     * 按退款单号查询退款结果
     * 业务侧发起退款后拿 refundNo 轮询，refundStatus：1-退款中 2-退款成功 3-退款失败
     *
     * @param refundNo 退款单号
     * @return 退款单；不存在返回 null
     */
    @GetMapping("findByRefundNo")
    @Operation(summary = "按退款单号查询退款结果", description = "refundStatus：1-退款中 2-退款成功 3-退款失败")
    @Parameters({@Parameter(name = "refundNo", description = "退款单号", required = true)})
    public RefundRecord findByRefundNo(@RequestParam("refundNo") Long refundNo) {
        return this.refundRecordService.findByRefundNo(refundNo);
    }

}

