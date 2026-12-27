package com.ruoyi.biz.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** 单位换算与精度工具（数量3位、金额2位、成本4位，HALF_UP） */
public class UnitConvertUtil
{
    public static final int QTY_SCALE = 3;
    public static final int AMOUNT_SCALE = 2;
    public static final int COST_SCALE = 4;

    public static BigDecimal toBaseQty(BigDecimal inputQty, BigDecimal convertRate)
    {
        if (inputQty == null || convertRate == null)
        {
            return BigDecimal.ZERO.setScale(QTY_SCALE);
        }
        return inputQty.multiply(convertRate).setScale(QTY_SCALE, RoundingMode.HALF_UP);
    }

    public static BigDecimal calcAmount(BigDecimal qty, BigDecimal price)
    {
        if (qty == null || price == null)
        {
            return BigDecimal.ZERO.setScale(AMOUNT_SCALE);
        }
        return qty.multiply(price).setScale(AMOUNT_SCALE, RoundingMode.HALF_UP);
    }

    public static BigDecimal toCost(BigDecimal numerator, BigDecimal denominator)
    {
        if (denominator == null || denominator.signum() == 0)
        {
            return BigDecimal.ZERO.setScale(COST_SCALE);
        }
        return numerator.divide(denominator, COST_SCALE, RoundingMode.HALF_UP);
    }
}
