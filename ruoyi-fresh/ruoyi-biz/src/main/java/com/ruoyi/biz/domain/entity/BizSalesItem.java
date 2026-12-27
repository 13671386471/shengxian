package com.ruoyi.biz.domain.entity;

import com.ruoyi.common.core.domain.BaseEntity;
import java.math.BigDecimal;

/**
 * biz_sales_item 对应实体（由 biz_schema.sql 生成骨架）
 */
public class BizSalesItem extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /**  */
    private Long id;
    /**  */
    private Long salesId;
    /**  */
    private Long productId;
    /**  */
    private String spec;
    /**  */
    private String unit;
    /**  */
    private BigDecimal convertRate;
    /**  */
    private BigDecimal orderQty;
    /**  */
    private BigDecimal orderBaseQty;
    /**  */
    private BigDecimal actualQty;
    /**  */
    private BigDecimal actualBaseQty;
    /**  */
    private BigDecimal salePrice;
    /**  */
    private BigDecimal lineAmount;
    /**  */
    private BigDecimal lockedQty;
    /**  */
    private Long lockAreaId;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getSalesId() { return salesId; }
    public void setSalesId(Long salesId) { this.salesId = salesId; }
    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }
    public String getSpec() { return spec; }
    public void setSpec(String spec) { this.spec = spec; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public BigDecimal getConvertRate() { return convertRate; }
    public void setConvertRate(BigDecimal convertRate) { this.convertRate = convertRate; }
    public BigDecimal getOrderQty() { return orderQty; }
    public void setOrderQty(BigDecimal orderQty) { this.orderQty = orderQty; }
    public BigDecimal getOrderBaseQty() { return orderBaseQty; }
    public void setOrderBaseQty(BigDecimal orderBaseQty) { this.orderBaseQty = orderBaseQty; }
    public BigDecimal getActualQty() { return actualQty; }
    public void setActualQty(BigDecimal actualQty) { this.actualQty = actualQty; }
    public BigDecimal getActualBaseQty() { return actualBaseQty; }
    public void setActualBaseQty(BigDecimal actualBaseQty) { this.actualBaseQty = actualBaseQty; }
    public BigDecimal getSalePrice() { return salePrice; }
    public void setSalePrice(BigDecimal salePrice) { this.salePrice = salePrice; }
    public BigDecimal getLineAmount() { return lineAmount; }
    public void setLineAmount(BigDecimal lineAmount) { this.lineAmount = lineAmount; }
    public BigDecimal getLockedQty() { return lockedQty; }
    public void setLockedQty(BigDecimal lockedQty) { this.lockedQty = lockedQty; }
    public Long getLockAreaId() { return lockAreaId; }
    public void setLockAreaId(Long lockAreaId) { this.lockAreaId = lockAreaId; }

    /* 展示用派生字段 */
    private String productName;
    private String baseUnit;
    private String auxUnit;
    private String areaName;

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public String getBaseUnit() { return baseUnit; }
    public void setBaseUnit(String baseUnit) { this.baseUnit = baseUnit; }
    public String getAuxUnit() { return auxUnit; }
    public void setAuxUnit(String auxUnit) { this.auxUnit = auxUnit; }
    public String getAreaName() { return areaName; }
    public void setAreaName(String areaName) { this.areaName = areaName; }
}
