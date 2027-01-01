package com.itxinfei.housekeeping.trade.controller.open;

import cn.hutool.core.util.StrUtil;
import com.itxinfei.housekeeping.common.expcetions.CommonException;
import com.itxinfei.housekeeping.trade.service.NotifyService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 模拟支付收银台与回调（仅 MOCK 渠道，测试环境用）。
 * <p>
 * 页面不落静态目录，直接由服务返回，避免网关静态资源规则不一致；
 * 回调与三方回调同路径风格 {@code /open/notify/mock/{enterpriseId}}，
 * 保证"回调 → 验签 → 金额校验 → 幂等 → MQ"整条链路被真实走一遍。
 *
 * @author itxinfei（心飞为你飞）
 */
@Slf4j
@RestController
@Tag(name = "白名单接口 - 模拟支付")
@RequestMapping("/open")
public class MockPayController {

    @Resource
    private NotifyService notifyService;

    /**
     * 收银台页面：扫码后打开，展示金额与交易单号，点"确认支付"触发回调。
     */
    @GetMapping(value = "/mock-pay/page", produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<String> page(@RequestParam("tradingOrderNo") Long tradingOrderNo,
                                       @RequestParam("amount") String amount,
                                       @RequestParam("enterpriseId") Long enterpriseId,
                                       @RequestParam("ts") Long timestamp,
                                       @RequestParam("sign") String sign) {
        String html = """
                <!DOCTYPE html>
                <html lang="zh-CN">
                <head>
                <meta charset="utf-8">
                <meta name="viewport" content="width=device-width,initial-scale=1">
                <title>模拟收银台</title>
                <style>
                  body{margin:0;font-family:'Noto Sans SC', -apple-system, "PingFang SC", "Microsoft YaHei", sans-serif;background:#f5f6f8;color:#1f2329}
                  .wrap{max-width:420px;margin:64px auto 0;padding:0 20px}
                  .card{background:#fff;border-radius:12px;padding:24px;border:1px solid #e5e6eb}
                  .badge{display:inline-block;font-size:12px;color:#8a6d3b;background:#fff7e6;border:1px solid #ffe7ba;border-radius:4px;padding:2px 8px;margin-bottom:16px}
                  .amount{font-size:36px;font-weight:600;letter-spacing:-.5px}
                  .amount small{font-size:16px;font-weight:400;margin-right:4px}
                  .row{display:flex;justify-content:space-between;font-size:14px;color:#646a73;margin-top:14px;word-break:break-all}
                  .btn{display:block;width:100%%;margin-top:24px;padding:14px;border:0;border-radius:8px;background:#0052d9;color:#fff;font-size:16px;cursor:pointer}
                  .btn:disabled{background:#c5c8ce;cursor:not-allowed}
                  .tip{font-size:12px;color:#8f959e;margin-top:16px;line-height:1.6}
                  .result{margin-top:20px;font-size:15px;text-align:center}
                </style>
                </head>
                <body>
                <div class="wrap">
                  <div class="card">
                    <span class="badge">模拟支付 · 非真实扣款</span>
                    <div class="amount"><small>￥</small>%s</div>
                    <div class="row"><span>交易单号</span><span>%s</span></div>
                    <div class="row"><span>商户标识</span><span>%s</span></div>
                    <button class="btn" id="payBtn">确认支付</button>
                    <div class="result" id="result"></div>
                    <p class="tip">该页面仅用于测试环境验证支付回调链路，不会产生任何资金变动。</p>
                  </div>
                </div>
                <script>
                  var prefix = location.pathname.indexOf('/trade/') === 0 ? '/trade' : '';
                  var action = prefix + '/open/notify/mock/' + %s;
                  document.getElementById('payBtn').onclick = function () {
                    var btn = this; btn.disabled = true; btn.textContent = '处理中…';
                    var body = 'tradingOrderNo=%s&amount=%s&enterpriseId=%s&ts=%s&sign=%s';
                    fetch(action, {
                      method: 'POST',
                      headers: {'Content-Type': 'application/x-www-form-urlencoded'},
                      body: body
                    }).then(function (res) {
                      return res.json().catch(function () { return {code: res.status}; });
                    }).then(function (data) {
                      var ok = data && data.code === 200;
                      document.getElementById('result').textContent = ok ? '支付成功，正在返回订单' : ('支付失败：' + (data && data.msg ? data.msg : '未知错误'));
                      document.getElementById('result').style.color = ok ? '#00a870' : '#d54941';
                      btn.textContent = ok ? '支付成功' : '重试';
                      btn.disabled = ok;
                    }).catch(function (e) {
                      document.getElementById('result').textContent = '网络异常：' + e.message;
                      document.getElementById('result').style.color = '#d54941';
                      btn.disabled = false; btn.textContent = '重试';
                    });
                  };
                </script>
                </body>
                </html>
                """.formatted(amount, tradingOrderNo, enterpriseId,
                enterpriseId, tradingOrderNo, amount, enterpriseId, timestamp, sign);
        return ResponseEntity.ok(html);
    }

    /**
     * 模拟支付回调：验签、有效期、金额、幂等，全部与三方回调同段逻辑。
     */
    @PostMapping("/notify/mock/{enterpriseId}")
    public ResponseEntity<Map<String, Object>> notify(@PathVariable("enterpriseId") Long enterpriseId,
                                                      @RequestParam("tradingOrderNo") Long tradingOrderNo,
                                                      @RequestParam("amount") String amount,
                                                      @RequestParam("ts") Long timestamp,
                                                      @RequestParam("sign") String sign) {
        Map<String, Object> body = new LinkedHashMap<>(4);
        try {
            this.notifyService.mockPayNotify(tradingOrderNo, amount, enterpriseId, timestamp, sign);
        } catch (CommonException e) {
            log.warn("模拟支付回调失败：tradingOrderNo={}, msg={}", tradingOrderNo, e.getMessage());
            body.put("code", HttpStatus.INTERNAL_SERVER_ERROR.value());
            body.put("msg", StrUtil.blankToDefault(e.getMessage(), "处理失败"));
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
        }
        body.put("code", HttpStatus.OK.value());
        body.put("msg", "success");
        return ResponseEntity.ok(body);
    }
}
