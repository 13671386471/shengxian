package com.ruoyi.biz.domain.entity;

import com.ruoyi.common.core.domain.BaseEntity;
import java.math.BigDecimal;

/**
 * biz_stock_check_item 对应实体（由 biz_schema.sql 生成骨架）
 */
public class BizStockCheckItem extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /**  */
    private Long id;
    /**  */
    private Long checkId;
    /**  */
    private Long productId;
    /**  */
    private Long areaId;
    /**  */
    private BigDecimal bookQty;
    /**  */
    private BigDecimal actualQty;
    /**  */
    private BigDecimal gainQty;
    /**  */
    private BigDecimal lossQty;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getCheckId() { return checkId; }
    public void setCheckId(Long checkId) { this.checkId = checkId; }
    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }
    public Long getAreaId() { return areaId; }
    public void setAreaId(Long areaId) { this.areaId = areaId; }
    public BigDecimal getBookQty() { return bookQty; }
    public void setBookQty(BigDecimal bookQty) { this.bookQty = bookQty; }
    public BigDecimal getActualQty() { return actualQty; }
    public void setActualQty(BigDecimal actualQty) { this.actualQty = actualQty; }
    public BigDecimal getGainQty() { return gainQty; }
    public void setGainQty(BigDecimal gainQty) { this.gainQty = gainQty; }
    public BigDecimal getLossQty() { return lossQty; }
    public void setLossQty(BigDecimal lossQty) { this.lossQty = lossQty; }

    private String productName; private String baseUnit; private String barcode; private String pinyinCode; private String areaName;
    public String getProductName(){return productName;} public void setProductName(String v){productName=v;}
    public String getBaseUnit(){return baseUnit;} public void setBaseUnit(String v){baseUnit=v;}
    public String getBarcode(){return barcode;} public void setBarcode(String v){barcode=v;}
    public String getPinyinCode(){return pinyinCode;} public void setPinyinCode(String v){pinyinCode=v;}
    public String getAreaName(){return areaName;} public void setAreaName(String v){areaName=v;}
}
