package com.ruoyi.biz.domain.entity;

import com.ruoyi.common.core.domain.BaseEntity;
import java.util.Date;

/**
 * biz_stock_in 对应实体（由 biz_schema.sql 生成骨架）
 */
public class BizStockIn extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /**  */
    private Long id;
    /**  */
    private String stockInNo;
    /**  */
    private Long arrivalId;
    /**  */
    private Long purchaseId;
    /**  */
    private Long supplierId;
    /**  */
    private Date inTime;
    /**  */
    private Long operatorId;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getStockInNo() { return stockInNo; }
    public void setStockInNo(String stockInNo) { this.stockInNo = stockInNo; }
    public Long getArrivalId() { return arrivalId; }
    public void setArrivalId(Long arrivalId) { this.arrivalId = arrivalId; }
    public Long getPurchaseId() { return purchaseId; }
    public void setPurchaseId(Long purchaseId) { this.purchaseId = purchaseId; }
    public Long getSupplierId() { return supplierId; }
    public void setSupplierId(Long supplierId) { this.supplierId = supplierId; }
    public Date getInTime() { return inTime; }
    public void setInTime(Date inTime) { this.inTime = inTime; }
    public Long getOperatorId() { return operatorId; }
    public void setOperatorId(Long operatorId) { this.operatorId = operatorId; }

    /* ===== 展示用派生字段 ===== */
    private String supplierName;
    private String purchaseNo;
    private java.util.List<com.ruoyi.biz.domain.entity.BizStockInItem> items;

    public String getSupplierName() { return supplierName; }
    public void setSupplierName(String supplierName) { this.supplierName = supplierName; }
    public String getPurchaseNo() { return purchaseNo; }
    public void setPurchaseNo(String purchaseNo) { this.purchaseNo = purchaseNo; }
    public java.util.List<com.ruoyi.biz.domain.entity.BizStockInItem> getItems() { return items; }
    public void setItems(java.util.List<com.ruoyi.biz.domain.entity.BizStockInItem> items) { this.items = items; }
}
