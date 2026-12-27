package com.ruoyi.biz.domain.entity;

import com.ruoyi.common.core.domain.BaseEntity;
import java.math.BigDecimal;

/**
 * biz_purchase_item 对应实体（由 biz_schema.sql 生成骨架）
 */
public class BizPurchaseItem extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /**  */
    private Long id;
    /**  */
    private Long purchaseId;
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
    private BigDecimal arrivedBaseQty;
    /**  */
    private BigDecimal inBaseQty;
    /**  */
    private BigDecimal purchasePrice;
    /**  */
    private BigDecimal amount;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getPurchaseId() { return purchaseId; }
    public void setPurchaseId(Long purchaseId) { this.purchaseId = purchaseId; }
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
    public BigDecimal getArrivedBaseQty() { return arrivedBaseQty; }
    public void setArrivedBaseQty(BigDecimal arrivedBaseQty) { this.arrivedBaseQty = arrivedBaseQty; }
    public BigDecimal getInBaseQty() { return inBaseQty; }
    public void setInBaseQty(BigDecimal inBaseQty) { this.inBaseQty = inBaseQty; }
    public BigDecimal getPurchasePrice() { return purchasePrice; }
    public void setPurchasePrice(BigDecimal purchasePrice) { this.purchasePrice = purchasePrice; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    /* ===== 展示用派生字段 ===== */
    private String productName;
    private String baseUnit;
    private String auxUnit;
    private BigDecimal remainBaseQty;

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public String getBaseUnit() { return baseUnit; }
    public void setBaseUnit(String baseUnit) { this.baseUnit = baseUnit; }
    public String getAuxUnit() { return auxUnit; }
    public void setAuxUnit(String auxUnit) { this.auxUnit = auxUnit; }
    public BigDecimal getRemainBaseQty() { return remainBaseQty; }
    public void setRemainBaseQty(BigDecimal remainBaseQty) { this.remainBaseQty = remainBaseQty; }
}
