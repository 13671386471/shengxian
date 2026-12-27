package com.ruoyi.biz.domain.entity;

import com.ruoyi.common.core.domain.BaseEntity;
import java.math.BigDecimal;

/**
 * biz_inventory 对应实体（由 biz_schema.sql 生成骨架）
 */
public class BizInventory extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /**  */
    private Long id;
    /**  */
    private Long productId;
    /**  */
    private Long areaId;
    /**  */
    private String batchNo;
    /**  */
    private BigDecimal qty;
    /**  */
    private BigDecimal lockQty;
    /**  */
    private BigDecimal avgCost;
    /**  */
    private Integer version;
    /** 逻辑删除标记（BizInventoryMapper 显式 resultMap 映射 del_flag，需提供 setter） */
    private String delFlag;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }
    public Long getAreaId() { return areaId; }
    public void setAreaId(Long areaId) { this.areaId = areaId; }
    public String getBatchNo() { return batchNo; }
    public void setBatchNo(String batchNo) { this.batchNo = batchNo; }
    public BigDecimal getQty() { return qty; }
    public void setQty(BigDecimal qty) { this.qty = qty; }
    public BigDecimal getLockQty() { return lockQty; }
    public void setLockQty(BigDecimal lockQty) { this.lockQty = lockQty; }
    public BigDecimal getAvgCost() { return avgCost; }
    public void setAvgCost(BigDecimal avgCost) { this.avgCost = avgCost; }
    public Integer getVersion() { return version; }
    public void setVersion(Integer version) { this.version = version; }
    public String getDelFlag() { return delFlag; }
    public void setDelFlag(String delFlag) { this.delFlag = delFlag; }

    /* 展示用派生字段 */
    private String productName;
    private String baseUnit;
    private String category;
    private java.math.BigDecimal minStock;
    private String areaName;
    private java.math.BigDecimal availableQty;
    private java.math.BigDecimal transitQty;

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public String getBaseUnit() { return baseUnit; }
    public void setBaseUnit(String baseUnit) { this.baseUnit = baseUnit; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public java.math.BigDecimal getMinStock() { return minStock; }
    public void setMinStock(java.math.BigDecimal minStock) { this.minStock = minStock; }
    public String getAreaName() { return areaName; }
    public void setAreaName(String areaName) { this.areaName = areaName; }
    public java.math.BigDecimal getAvailableQty() { return availableQty; }
    public void setAvailableQty(java.math.BigDecimal availableQty) { this.availableQty = availableQty; }
    public java.math.BigDecimal getTransitQty() { return transitQty; }
    public void setTransitQty(java.math.BigDecimal transitQty) { this.transitQty = transitQty; }
}
