package com.itxinfei.housekeeping.common.expcetions;

import static com.itxinfei.housekeeping.common.constants.ErrorInfo.Msg.REQUEST_TIME_OUT;
import static java.net.HttpURLConnection.HTTP_CLIENT_TIMEOUT;

/**
 * 请求超时异常
 *
 * @author itxinfei（心飞为你飞）
 */
public class RequestTimeoutException extends CommonException {

    public RequestTimeoutException() {
        this(REQUEST_TIME_OUT);
    }

    public RequestTimeoutException(String message) {
        super(HTTP_CLIENT_TIMEOUT, message);
    }

    public RequestTimeoutException(Throwable throwable, String message) {
        super(throwable, HTTP_CLIENT_TIMEOUT, message);
    }

    public RequestTimeoutException(Throwable throwable) {
        super(throwable, HTTP_CLIENT_TIMEOUT, REQUEST_TIME_OUT);
    }

}
