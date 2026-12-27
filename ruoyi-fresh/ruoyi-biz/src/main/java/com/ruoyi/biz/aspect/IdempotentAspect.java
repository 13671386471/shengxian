package com.ruoyi.biz.aspect;

import java.lang.reflect.Field;
import java.util.Date;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import com.ruoyi.biz.annotation.Idempotent;
import com.ruoyi.biz.constant.BizErrorCode;
import com.ruoyi.biz.domain.entity.BizIdempotent;
import com.ruoyi.biz.mapper.BizIdempotentMapper;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;

/**
 * 幂等 AOP：利用 biz_idempotent.request_no 唯一索引抢占；业务异常时清理记录允许重试。
 */
@Aspect
@Component
@Order(1)  // 保证幂等切面在事务等其它切面最外层：先独立抢占唯一键，失败可清理重试
public class IdempotentAspect
{
    @Autowired
    private BizIdempotentMapper idempotentMapper;

    @Around("@annotation(idempotent)")
    public Object around(ProceedingJoinPoint joinPoint, Idempotent idempotent) throws Throwable
    {
        String requestNo = extractRequestNo(joinPoint, idempotent.requestNoField());
        if (StringUtils.isEmpty(requestNo))
        {
            throw new ServiceException("缺少幂等请求号 requestNo", BizErrorCode.PARAM_INVALID);
        }
        BizIdempotent record = new BizIdempotent();
        record.setRequestNo(requestNo);
        record.setBizType(idempotent.bizType());
        record.setCreateTime(new Date());
        try
        {
            idempotentMapper.insert(record);
        }
        catch (DuplicateKeyException e)
        {
            BizIdempotent exists = idempotentMapper.selectByRequestNo(requestNo);
            throw new ServiceException("操作已提交，请勿重复提交" +
                (exists != null && exists.getBizNo() != null ? "（单号：" + exists.getBizNo() + "）" : ""),
                BizErrorCode.PARAM_INVALID);
        }
        try
        {
            return joinPoint.proceed();
        }
        catch (Throwable e)
        {
            idempotentMapper.deleteByRequestNo(requestNo);
            throw e;
        }
    }

    private String extractRequestNo(ProceedingJoinPoint joinPoint, String fieldName)
    {
        Object[] args = joinPoint.getArgs();
        // 1) 优先从 DTO / Cmd 对象反射同名字段
        for (Object arg : args)
        {
            if (arg == null || arg instanceof String)
            {
                continue;
            }
            try
            {
                Field field = arg.getClass().getDeclaredField(fieldName);
                field.setAccessible(true);
                Object value = field.get(arg);
                if (value instanceof String)
                {
                    return (String) value;
                }
            }
            catch (NoSuchFieldException ignored)
            {
                // 继续检查下一个入参
            }
            catch (IllegalAccessException e)
            {
                throw new ServiceException("读取幂等请求号失败: " + fieldName, BizErrorCode.PARAM_INVALID);
            }
        }
        // 2) 散参方法：按参数名精确匹配，避免把 period / remark 等 String 误判为 requestNo
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String[] names = signature.getParameterNames();
        if (names != null)
        {
            for (int i = 0; i < names.length && i < args.length; i++)
            {
                if (fieldName.equals(names[i]) && args[i] instanceof String)
                {
                    return (String) args[i];
                }
            }
        }
        // 3) 兜底：仅当方法恰好只有一个 String 入参时（兼容未开启 -parameters 的历史签名）
        String only = null;
        int count = 0;
        for (Object arg : args)
        {
            if (arg instanceof String)
            {
                only = (String) arg;
                count++;
            }
        }
        return count == 1 ? only : null;
    }
}
