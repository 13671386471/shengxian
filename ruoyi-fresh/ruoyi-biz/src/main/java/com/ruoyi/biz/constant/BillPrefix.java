package com.ruoyi.biz.constant;

/** 单据号前缀：前缀 + yyyyMMdd + 6位序号 */
public enum BillPrefix
{
    CG("采购单"), DH("到货登记"), RK("入库单"), XS("销售订单"), FJ("分拣单"),
    CK("销售出库单"), PD("盘点单"), BS("报损单"), DB("调拨单"), SK("收款单"), DZ("对账单");

    private final String label;

    BillPrefix(String label)
    {
        this.label = label;
    }

    public String code()
    {
        return name();
    }

    public String label()
    {
        return label;
    }
}
