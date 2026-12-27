package com.ruoyi.biz.domain.entity;

import com.ruoyi.common.core.domain.BaseEntity;
import java.math.BigDecimal;

/**
 * biz_product 对应实体（由 biz_schema.sql 生成骨架）
 */
public class BizProduct extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /**  */
    private Long id;
    /**  */
    private String name;
    /**  */
    private String category;
    /**  */
    private String spec;
    /**  */
    private String baseUnit;
    /**  */
    private String auxUnit;
    /**  */
    private BigDecimal convertRate;
    /**  */
    private String barcode;
    /**  */
    private String pinyinCode;
    /**  */
    private Long defaultSupplierId;
    /**  */
    private String storageTemp;
    /**  */
    private String isWeigh;
    /**  */
    private BigDecimal minStock;
    /**  */
    private String imageUrl;
    /**  */
    private String status;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getSpec() { return spec; }
    public void setSpec(String spec) { this.spec = spec; }
    public String getBaseUnit() { return baseUnit; }
    public void setBaseUnit(String baseUnit) { this.baseUnit = baseUnit; }
    public String getAuxUnit() { return auxUnit; }
    public void setAuxUnit(String auxUnit) { this.auxUnit = auxUnit; }
    public BigDecimal getConvertRate() { return convertRate; }
    public void setConvertRate(BigDecimal convertRate) { this.convertRate = convertRate; }
    public String getBarcode() { return barcode; }
    public void setBarcode(String barcode) { this.barcode = barcode; }
    public String getPinyinCode() { return pinyinCode; }
    public void setPinyinCode(String pinyinCode) { this.pinyinCode = pinyinCode; }
    public Long getDefaultSupplierId() { return defaultSupplierId; }
    public void setDefaultSupplierId(Long defaultSupplierId) { this.defaultSupplierId = defaultSupplierId; }
    public String getStorageTemp() { return storageTemp; }
    public void setStorageTemp(String storageTemp) { this.storageTemp = storageTemp; }
    public String getIsWeigh() { return isWeigh; }
    public void setIsWeigh(String isWeigh) { this.isWeigh = isWeigh; }
    public BigDecimal getMinStock() { return minStock; }
    public void setMinStock(BigDecimal minStock) { this.minStock = minStock; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
