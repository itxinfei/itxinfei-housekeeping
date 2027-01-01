package com.itxinfei.housekeeping.common.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 幂等注解：标注在 Controller 方法上，防止同一用户在同一接口上的重复提交（GAP-API-004）。
 *
 * <p>幂等键优先级：请求头 {@code IDEMPOTENT-KEY}（客户端生成、重试时复用） &gt; {@link #keySpel()} 表达式结果。
 * 命中已存在的键时直接返回「操作处理中，请勿重复提交」，不再执行业务逻辑；两者都为空时不启用幂等并放行。</p>
 *
 * <pre>
 * &#64;PutMapping
 * &#64;Idempotent(keySpel = "#{phoneCode}", expireSeconds = 60)
 * public void update(@RequestParam("phoneCode") String phoneCode) { ... }
 *
 * &#64;PostMapping
 * &#64;Idempotent(keySpel = "#{evaluationSubmitReqDTO.ordersId}", expireSeconds = 30)
 * public BooleanResDTO submit(@RequestBody EvaluationSubmitReqDTO dto) { ... }
 * </pre>
 *
 * @author itxinfei（心飞为你飞）
 */
@Documented
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Idempotent {

    /**
     * 业务键 SpEL 模板，语法与 {@code Lock} 注解一致（引用方法参数，占位符 {@code #{参数名.属性}}），
     * 支持字面量拼接，如 {@code "eval:#{dto.ordersId}"}。
     * <p>为空时表示依赖请求头 {@code IDEMPOTENT-KEY} 作为幂等令牌。</p>
     */
    String keySpel() default "";

    /**
     * 幂等键有效期（秒），默认 300 秒
     */
    int expireSeconds() default 300;

    /**
     * 重复提交时的提示文案
     */
    String message() default "操作处理中，请勿重复提交";
}
