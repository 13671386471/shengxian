package com.ruoyi.biz.domain.bo;

import java.math.BigDecimal;

/** 期初库存初始化入参（阶段 6 / T-02，必须经 InventoryService.change 写 INIT 流水） */
public class InventoryInitCmd
{
    private Long productId;
    private Long areaId;
    private BigDecimal qty;
    private BigDecimal unitCost;
    private String requestNo;

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }
    public Long getAreaId() { return areaId; }
    public void setAreaId(Long areaId) { this.areaId = areaId; }
    public BigDecimal getQty() { return qty; }
    public void setQty(BigDecimal qty) { this.qty = qty; }
    public BigDecimal getUnitCost() { return unitCost; }
    public void setUnitCost(BigDecimal unitCost) { this.unitCost = unitCost; }
    public String getRequestNo() { return requestNo; }
    public void setRequestNo(String requestNo) { this.requestNo = requestNo; }
}
