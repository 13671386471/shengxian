package com.ruoyi.biz.enums;

/** 库存流水业务类型 */
public enum InventoryBizType
{
    STOCK_IN("采购入库"),
    STOCK_OUT("销售出库"),
    LOSS("库存报损"),
    TRANSFER_OUT("调拨出库"),
    TRANSFER_IN("调拨入库"),
    CHECK_GAIN("盘盈"),
    CHECK_LOSS("盘亏"),
    LOCK("预占锁定"),
    UNLOCK("释放锁定"),
    INIT("期初入库");

    private final String label;

    InventoryBizType(String label)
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
