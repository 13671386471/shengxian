package com.ruoyi.biz.domain.bo;

import java.math.BigDecimal;

/**
 * 库存变动统一入参（设计文档 6.4）
 * 所有数量变动一律以基本单位计，qtyDelta/lockDelta 可正可负。
 */
public class BizInventoryChangeCmd
{
    private String bizType;
    private String bizNo;
    private Long productId;
    private Long areaId;
    private String batchNo = "DEFAULT";
    private BigDecimal qtyDelta = BigDecimal.ZERO;
    private BigDecimal lockDelta = BigDecimal.ZERO;
    private BigDecimal unitCost = BigDecimal.ZERO;
    private BigDecimal amount = BigDecimal.ZERO;
    private Long operatorId;

    public String getBizType() { return bizType; }
    public void setBizType(String bizType) { this.bizType = bizType; }
    public String getBizNo() { return bizNo; }
    public void setBizNo(String bizNo) { this.bizNo = bizNo; }
    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }
    public Long getAreaId() { return areaId; }
    public void setAreaId(Long areaId) { this.areaId = areaId; }
    public String getBatchNo() { return batchNo; }
    public void setBatchNo(String batchNo) { this.batchNo = batchNo; }
    public BigDecimal getQtyDelta() { return qtyDelta; }
    public void setQtyDelta(BigDecimal qtyDelta) { this.qtyDelta = qtyDelta; }
    public BigDecimal getLockDelta() { return lockDelta; }
    public void setLockDelta(BigDecimal lockDelta) { this.lockDelta = lockDelta; }
    public BigDecimal getUnitCost() { return unitCost; }
    public void setUnitCost(BigDecimal unitCost) { this.unitCost = unitCost; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public Long getOperatorId() { return operatorId; }
    public void setOperatorId(Long operatorId) { this.operatorId = operatorId; }
}
