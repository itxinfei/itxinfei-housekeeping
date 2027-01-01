package com.itxinfei.housekeeping.statemachine.core;

/**
 * 状态变量事件抽象接口
 *
 * @author itxinfei（心飞为你飞）
 */

public interface StatusChangeEvent {

    /**
     * 原始状态
     */
    StatusDefine getSourceStatus();

    /**
     * 变更后的状态
     */
    StatusDefine getTargetStatus();

    /**
     * @return 返回事件描述
     */
    String getDesc();

    /**
     * @return 返回事件代码
     */
    String getCode();

}