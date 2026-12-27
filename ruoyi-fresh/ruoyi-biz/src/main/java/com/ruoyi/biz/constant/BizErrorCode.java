package com.ruoyi.biz.constant;

/**
 * 业务错误码（对应《开发设计文档》3.2 节）
 * B1001~B1099 参数/单据不存在或状态非法
 * B2001~B2099 库存不足/超卖/预占冲突/盘点冻结
 * B3001~B3099 金额/收款/对账校验失败
 * B4001~B4099 权限与数据隔离拒绝
 */
public class BizErrorCode
{
    public static final int PARAM_INVALID = 1001;
    public static final int STATUS_ILLEGAL = 1002;
    public static final int PRICE_NOT_FOUND = 1003;
    public static final int OVER_RECEIPT = 1004;
    public static final int EXPORT_LIMIT = 1005;

    public static final int STOCK_NOT_ENOUGH = 2001;
    public static final int CONCURRENT_CONFLICT = 2002;
    public static final int STOCK_FROZEN = 2003;

    public static final int PAYMENT_EXCEED = 3001;
    public static final int STATEMENT_ERROR = 3002;

    public static final int ACCESS_DENIED = 4001;

    public static String code(int code)
    {
        return "B" + code;
    }
}
