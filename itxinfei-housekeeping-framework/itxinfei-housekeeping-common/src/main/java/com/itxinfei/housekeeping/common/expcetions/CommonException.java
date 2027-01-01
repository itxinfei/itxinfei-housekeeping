package com.itxinfei.housekeeping.common.expcetions;

import cn.hutool.http.HttpStatus;
import com.itxinfei.housekeeping.common.constants.ErrorInfo;
import lombok.Data;
import lombok.EqualsAndHashCode;

import static java.net.HttpURLConnection.HTTP_BAD_REQUEST;

/**
 * 业务异常。
 *
 * <p>对外通过 {@code code + message} 透传；包装底层异常时保留根因 cause，避免堆栈丢失。</p>
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class CommonException extends RuntimeException {
    private int code;
    private String message;

    public CommonException() {
        this.code = HTTP_BAD_REQUEST;
        this.message = ErrorInfo.Msg.PROCESS_FAILD;
    }

    public CommonException(int code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }

    public CommonException(Throwable throwable, int code, String message) {
        super(message, throwable);
        this.code = code;
        this.message = message;
    }

    public CommonException(String message) {
        this(HttpStatus.HTTP_INTERNAL_ERROR, message);
    }

    public CommonException(String message, Throwable cause) {
        super(message, cause);
        this.code = HttpStatus.HTTP_INTERNAL_ERROR;
        this.message = message;
    }

}
