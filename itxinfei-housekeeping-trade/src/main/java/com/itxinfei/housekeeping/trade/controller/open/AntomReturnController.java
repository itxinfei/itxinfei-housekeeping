package com.itxinfei.housekeeping.trade.controller.open;

import cn.hutool.core.util.StrUtil;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Antom 托管收银台支付完成后的同步跳回页。
 * <p>
 * Antom 的 createPaymentSession 把 paymentRedirectUrl 当必填参数，所以必须有这个落地页。
 * 这里只做提示，不查单、不改单：支付结果一律以异步通知/查询接口为准，
 * 同步跳转可以被用户手动篡改，不能作为付款依据。
 *
 * @author itxinfei（心飞为你飞）
 */
@RestController("antomReturnController")
@Tag(name = "白名单接口 - Antom 同步跳回")
@RequestMapping("/open/antom")
public class AntomReturnController {

    private static final String TEMPLATE = """
            <!doctype html>
            <html lang="zh-CN">
            <head>
              <meta charset="utf-8">
              <meta name="viewport" content="width=device-width, initial-scale=1">
              <title>支付结果</title>
              <style>
                body { margin: 0; font-family: 'Noto Sans SC', -apple-system, "PingFang SC", "Microsoft YaHei", sans-serif;
                       background: #f5f6f7; color: #1f2329; }
                .card { max-width: 480px; margin: 64px auto; background: #fff; border-radius: 12px;
                        padding: 32px 24px; box-shadow: 0 2px 12px rgba(0,0,0,.06); text-align: center; }
                .title { font-size: 20px; font-weight: 600; margin-bottom: 12px; }
                .desc { font-size: 14px; line-height: 1.7; color: #646a73; }
                .no { margin-top: 16px; font-size: 13px; color: #8f959e; }
              </style>
            </head>
            <body>
              <div class="card">
                <div class="title">支付流程已提交</div>
                <div class="desc">请以订单页的支付状态为准。<br>若已扣款但订单仍显示未支付，请勿重复支付，稍后再查看或联系客服。</div>
                <div class="no">交易单号：%s</div>
              </div>
            </body>
            </html>
            """;

    @GetMapping("return")
    public ResponseEntity<String> antomReturn(@RequestParam(value = "tradingOrderNo", required = false) String tradingOrderNo) {
        String no = StrUtil.isBlank(tradingOrderNo) ? "-" : StrUtil.trim(tradingOrderNo);
        return ResponseEntity.ok()
                .contentType(MediaType.valueOf("text/html;charset=UTF-8"))
                .body(TEMPLATE.formatted(no));
    }
}
