package com.itxinfei.housekeeping.common.expcetions;

/**
 * @author itxinfei（心飞为你飞）
 */
public class ElasticSearchException extends CommonException {
    public ElasticSearchException() {
    }

    public ElasticSearchException(int code, String message) {
        super(code, message);
    }

    public ElasticSearchException(Throwable throwable, int code, String message) {
        super(throwable, code, message);
    }

    public ElasticSearchException(String message) {
        super(message);
    }
}
