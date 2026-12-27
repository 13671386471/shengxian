package com.ruoyi.biz.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 写接口幂等注解：从入参中提取 requestNo，写入 biz_idempotent 抢占唯一键。
 * 前端点击后立即生成并冻结 requestNo，重试沿用同一值。
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Idempotent
{
    /** 业务类型：DELIVER/PAYMENT/ARRIVAL/CHECK/SCAN_CHECK 等 */
    String bizType();

    /** 入参中 requestNo 的属性名，默认 requestNo */
    String requestNoField() default "requestNo";
}
