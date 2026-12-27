package com.ruoyi.biz.domain.entity;

import com.ruoyi.common.core.domain.BaseEntity;
import java.math.BigDecimal;

/**
 * biz_stock_in_item 对应实体（由 biz_schema.sql 生成骨架）
 */
public class BizStockInItem extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /**  */
    private Long id;
    /**  */
    private Long stockInId;
    /**  */
    private Long arrivalRecordId;
    /**  */
    private Long productId;
    /**  */
    private Long areaId;
    /**  */
    private BigDecimal inQty;
    /**  */
    private BigDecimal unitCost;
    /**  */
    private BigDecimal amount;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getStockInId() { return stockInId; }
    public void setStockInId(Long stockInId) { this.stockInId = stockInId; }
    public Long getArrivalRecordId() { return arrivalRecordId; }
    public void setArrivalRecordId(Long arrivalRecordId) { this.arrivalRecordId = arrivalRecordId; }
    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }
    public Long getAreaId() { return areaId; }
    public void setAreaId(Long areaId) { this.areaId = areaId; }
    public BigDecimal getInQty() { return inQty; }
    public void setInQty(BigDecimal inQty) { this.inQty = inQty; }
    public BigDecimal getUnitCost() { return unitCost; }
    public void setUnitCost(BigDecimal unitCost) { this.unitCost = unitCost; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    /* ===== 展示用派生字段 ===== */
    private String productName;
    private String areaName;
    private String baseUnit;

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public String getAreaName() { return areaName; }
    public void setAreaName(String areaName) { this.areaName = areaName; }
    public String getBaseUnit() { return baseUnit; }
    public void setBaseUnit(String baseUnit) { this.baseUnit = baseUnit; }
}
