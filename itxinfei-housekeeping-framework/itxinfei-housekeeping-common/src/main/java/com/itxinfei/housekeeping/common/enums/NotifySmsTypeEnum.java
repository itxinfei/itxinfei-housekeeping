package com.itxinfei.housekeeping.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 通知类短信业务类型。
 *
 * <p>与 {@link SmsBussinessTypeEnum}（登录/注册验证码）区分：本枚举面向订单进度、认证结果、
 * 账号状态等<b>通知触达</b>场景。当前为测试假实现，模板文案在服务端本地渲染；
 * 接真实短信通道时，仅需将 {@link #template} 替换为平台模板 ID 并改下发动作。</p>
 *
 * @author itxinfei（心飞为你飞）
 */
@Getter
@AllArgsConstructor
public enum NotifySmsTypeEnum {

    /** 接单成功通知（服务者/机构员工） */
    ORDER_ACCEPTED(1, "接单成功通知", "【心飞家政】您已成功接单，订单编号{orderNo}，服务时间{serveTime}，请按时上门。"),
    /** 服务单取消通知 */
    ORDER_CANCELED(2, "服务单取消通知", "【心飞家政】您的订单{orderNo}已取消，如有疑问请联系客服。"),
    /** 认证结果通知（通过/驳回） */
    CERT_RESULT(3, "认证结果通知", "【心飞家政】您的认证申请{result}，{reason}。"),
    /** 账号冻结通知 */
    ACCOUNT_FROZEN(4, "账号冻结通知", "【心飞家政】您的账号已被冻结，如有疑问请联系客服。"),
    /** 服务到期/进度提醒 */
    ORDER_REMIND(5, "服务到期提醒", "【心飞家政】温馨提醒：订单{orderNo}将于{serveTime}开始服务，请做好准备。");

    private final int code;
    private final String desc;
    private final String template;

    /**
     * 按编码解析枚举，非法值返回 null。
     *
     * @param code 业务编码
     * @return 对应枚举，未匹配返回 null
     */
    public static NotifySmsTypeEnum codeOf(Integer code) {
        if (code == null) {
            return null;
        }
        for (NotifySmsTypeEnum type : values()) {
            if (type.code == code) {
                return type;
            }
        }
        return null;
    }
}
