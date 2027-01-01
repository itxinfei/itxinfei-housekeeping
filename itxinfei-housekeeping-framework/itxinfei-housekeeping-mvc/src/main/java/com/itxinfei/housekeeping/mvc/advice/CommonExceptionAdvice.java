package com.itxinfei.housekeeping.mvc.advice;

import com.itxinfei.housekeeping.common.constants.ErrorInfo;
import com.itxinfei.housekeeping.common.expcetions.CommonException;
import com.itxinfei.housekeeping.common.utils.*;
import com.itxinfei.housekeeping.mvc.constants.HeaderConstants;
import com.itxinfei.housekeeping.mvc.model.Result;
import com.itxinfei.housekeeping.mvc.utils.RequestUtils;
import com.itxinfei.housekeeping.mvc.utils.ResponseUtils;
import feign.FeignException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import static com.itxinfei.housekeeping.mvc.constants.HeaderConstants.BODY_PROCESSED;

/**
 * @author itxinfei（心飞为你飞）
 */
@RestControllerAdvice
@Slf4j
public class CommonExceptionAdvice {


    /**
     * 捕获feign异常
     * @param e
     * @return
     */
    @ExceptionHandler({FeignException.class})
    public Result feignException(FeignException e) {
        ResponseUtils.setResponseHeader(BODY_PROCESSED, "1");
        Object headerValue = e.responseHeaders().get(HeaderConstants.INNER_ERROR);

        if(RequestUtils.getRequest().getRequestURL().toString().contains("/inner/")) {
            // 内部接口调用内部接口，异常抛出
            if(ObjectUtils.isNull(headerValue)) {
                throw new CommonException(ErrorInfo.Msg.REQUEST_FAILD);
            }else {
                String encodeMsg = JsonUtils.parseArray(headerValue).getStr(0);
                String[] msgs = Base64Utils.decodeStr(encodeMsg).split("\\|");
                throw new CommonException(NumberUtils.parseInt(msgs[0]), msgs[1]);
            }
        }else {
            // 外部接口调用内部接口异常捕获
            if(ObjectUtils.isNull(headerValue)) {
                return Result.error(ErrorInfo.Msg.REQUEST_FAILD);
            }else {
                String encodeMsg = JsonUtils.parseArray(headerValue).getStr(0);
                String[] msgs = Base64Utils.decodeStr(encodeMsg).split("\\|");
                return Result.error(NumberUtils.parseInt(msgs[0]), msgs[1]);
            }
        }
    }

    /**
     * 自定义异常处理
     * @param e
     * @return
     */
    @ExceptionHandler({CommonException.class})
    public Result customException(CommonException e) {
        log.error("请求异常，message:{},e", e.getMessage(),e);
        // 标识异常已被处理
        ResponseUtils.setResponseHeader(BODY_PROCESSED, "1");
        if(RequestUtils.getRequest().getRequestURL().toString().contains("/inner/")) {
            CommonException commonException = new CommonException(e.getCode(), e.getMessage());
            ResponseUtils.setResponseHeader(HeaderConstants.INNER_ERROR, Base64Utils.encodeStr(e.getCode() + "|" + e.getMessage()));
            throw commonException;
        }
        return Result.error(e.getCode(), e.getMessage());
    }

    /**
     * 非自定义异常处理
     * @param e 异常
     * @return
     */
    @ExceptionHandler({Exception.class})
    public Result noCustomException(Exception e) {
        log.error("请求异常，", e);
        // 标识异常已被处理
        ResponseUtils.setResponseHeader(BODY_PROCESSED, "1");
        if(RequestUtils.getRequest().getRequestURL().toString().contains("/inner/")) {
            CommonException commonException = new CommonException(ErrorInfo.Msg.REQUEST_FAILD);

            ResponseUtils.setResponseHeader(HeaderConstants.INNER_ERROR, Base64Utils.encodeStr( "500|" + ErrorInfo.Msg.REQUEST_FAILD));
            throw commonException;
        }
        return Result.error(ErrorInfo.Msg.REQUEST_FAILD);
    }



}
