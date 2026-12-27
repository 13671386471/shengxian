package com.ruoyi.biz.util;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import com.ruoyi.biz.constant.BillPrefix;

/**
 * 单号生成：前缀 + yyyyMMdd + 6位序号（Redis INCR，允许跳号）
 */
@Component
public class BillNoUtil
{
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyyMMdd");

    @Autowired
    private StringRedisTemplate redisTemplate;

    public String next(BillPrefix prefix)
    {
        String date = LocalDate.now().format(DATE_FMT);
        String key = "biz:billno:" + prefix.code() + ":" + date;
        Long seq = redisTemplate.opsForValue().increment(key);
        redisTemplate.expire(key, Duration.ofDays(2));
        return prefix.code() + date + String.format("%06d", seq == null ? 1L : seq);
    }
}
