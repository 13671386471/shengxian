package com.ruoyi.biz.domain.bo;

import java.math.BigDecimal;

/** 分拣实出录入明细（录入单位） */
public class SortSubmitItemCmd
{
    private Long salesItemId;
    private BigDecimal actualQty;
    public Long getSalesItemId() { return salesItemId; }
    public void setSalesItemId(Long salesItemId) { this.salesItemId = salesItemId; }
    public BigDecimal getActualQty() { return actualQty; }
    public void setActualQty(BigDecimal actualQty) { this.actualQty = actualQty; }
}
