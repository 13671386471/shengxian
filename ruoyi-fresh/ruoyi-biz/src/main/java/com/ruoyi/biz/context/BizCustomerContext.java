package com.ruoyi.biz.context;

/** 小程序客户端上下文（ThreadLocal，Filter 结束时务必 clear） */
public class BizCustomerContext
{
    private static final ThreadLocal<Long> CUSTOMER_ID = new ThreadLocal<>();
    private static final ThreadLocal<String> OPENID = new ThreadLocal<>();

    public static void set(Long customerId, String openid)
    {
        CUSTOMER_ID.set(customerId);
        OPENID.set(openid);
    }

    public static Long getCustomerId()
    {
        return CUSTOMER_ID.get();
    }

    public static String getOpenid()
    {
        return OPENID.get();
    }

    public static boolean isCustomer()
    {
        return CUSTOMER_ID.get() != null;
    }

    public static void clear()
    {
        CUSTOMER_ID.remove();
        OPENID.remove();
    }
}
