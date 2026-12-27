package com.ruoyi.biz.enums;

/** 结算状态（由收款记录派生，不冗余落订单实收金额） */
public enum SettlementStatus
{
    UNPAID, PARTIAL, PAID;

    public static SettlementStatus of(java.math.BigDecimal receivable, java.math.BigDecimal paid)
    {
        if (paid == null || paid.signum() <= 0)
        {
            return UNPAID;
        }
        return paid.compareTo(receivable) >= 0 ? PAID : PARTIAL;
    }
}
