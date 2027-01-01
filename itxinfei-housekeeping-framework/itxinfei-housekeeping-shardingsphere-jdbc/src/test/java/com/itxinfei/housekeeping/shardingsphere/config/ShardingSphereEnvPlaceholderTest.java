package com.itxinfei.housekeeping.shardingsphere.config;

import org.junit.jupiter.api.Test;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.StandardEnvironment;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 分片数据源自定义占位符 #{...} 的解析行为验证。
 *
 * <p>重点守住三条边界：
 * 1. #{KEY} 必须被 Spring Environment 取值替换（含 $ 等特殊字符不得破坏替换）；
 * 2. ShardingSphere 自己的 Groovy 分片表达式 ${...} 必须原样保留，否则整份配置报废；
 * 3. KEY 未定义时必须快速失败并点名变量，不允许静默使用假口令。
 *
 * @author itxinfei（心飞为你飞）
 */
class ShardingSphereEnvPlaceholderTest {

    private StandardEnvironment envWith(String key, String value) {
        StandardEnvironment env = new StandardEnvironment();
        Map<String, Object> source = new HashMap<>();
        source.put(key, value);
        env.getPropertySources().addFirst(new MapPropertySource("test", source));
        return env;
    }

    @Test
    void replacesCustomPlaceholderAndKeepsGroovyExpression() {
        String yaml = "password: \"#{NACOS_PASSWORD}\"\n"
                + "actualDataNodes: itxinfei_housekeeping_orders_${0..2}.orders_${user_id % 3}\n";

        String out = new ShardingSphereAutoConfiguration()
                .resolveEnvPlaceholders(yaml, envWith("NACOS_PASSWORD", "s3cret$1"));

        assertTrue(out.contains("password: \"s3cret$1\""), "自定义占位符应被替换为环境取值（含 $ 也安全）");
        assertTrue(out.contains("${0..2}"), "ShardingSphere 的区间表达式必须原样保留");
        assertTrue(out.contains("${user_id % 3}"), "ShardingSphere 的取模表达式必须原样保留");
    }

    @Test
    void missingVariableFailsFastWithName() {
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> new ShardingSphereAutoConfiguration()
                        .resolveEnvPlaceholders("password: \"#{NOPE}\"", envWith("NACOS_PASSWORD", "x")));

        assertTrue(ex.getMessage().contains("NOPE"), "异常信息应指明缺失的变量名");
    }

    @Test
    void yamlWithoutPlaceholderUnchanged() {
        String yaml = "url: jdbc:mysql://127.0.0.1:3306/itxinfei_housekeeping_orders_0\n";

        assertEquals(yaml, new ShardingSphereAutoConfiguration()
                .resolveEnvPlaceholders(yaml, envWith("NACOS_PASSWORD", "x")));
    }
}
