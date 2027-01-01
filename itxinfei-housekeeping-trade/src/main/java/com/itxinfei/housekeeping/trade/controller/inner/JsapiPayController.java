package com.itxinfei.housekeeping.trade.controller.inner;

import cn.hutool.core.bean.BeanUtil;
import com.itxinfei.housekeeping.api.trade.JsapiPayApi;
import com.itxinfei.housekeeping.api.trade.dto.request.JsapiPayReqDTO;
import com.itxinfei.housekeeping.api.trade.dto.response.JsapiPayResDTO;
import com.itxinfei.housekeeping.trade.model.domain.Trading;
import com.itxinfei.housekeeping.trade.service.JsapiPayService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * JSAPI / 小程序支付内部接口
 *
 * @author itxinfei（心飞为你飞）
 */
@Validated
@RestController("innerJsapiPayController")
@Tag(name = "内部接口 - JSAPI支付")
@RequestMapping("/inner/jsapi")
public class JsapiPayController implements JsapiPayApi {

    @Resource
    private JsapiPayService jsapiPayService;

    @Override
    @PostMapping
    @Operation(summary = "JSAPI 交易预创建", description = "生成预支付交易单，返回小程序端调起支付参数")
    public JsapiPayResDTO createJsapiTrading(@RequestBody JsapiPayReqDTO reqDTO) {
        Trading tradingEntity = BeanUtil.toBean(reqDTO, Trading.class);
        Trading trading = jsapiPayService.createJsapiTrading(tradingEntity);
        return BeanUtil.toBean(trading, JsapiPayResDTO.class);
    }
}
