package com.ruoyi.biz.domain.entity;

import com.ruoyi.common.core.domain.BaseEntity;
import java.math.BigDecimal;
import java.util.Date;

/**
 * biz_arrival_record 对应实体（由 biz_schema.sql 生成骨架）
 */
public class BizArrivalRecord extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /**  */
    private Long id;
    /**  */
    private String arrivalNo;
    /**  */
    private Long purchaseId;
    /**  */
    private Long purchaseItemId;
    /**  */
    private Long productId;
    /**  */
    private Long areaId;
    /**  */
    private BigDecimal arrivalQty;
    /**  */
    private BigDecimal lossQty;
    /**  */
    private String lossReason;
    /**  */
    private String lossBearer;
    /**  */
    private String qualityResult;
    /**  */
    private BigDecimal rejectQty;
    /**  */
    private String rejectReason;
    /**  */
    private BigDecimal inQty;
    /**  */
    private BigDecimal settleQty;
    /**  */
    private BigDecimal unitCost;
    /**  */
    private Date arrivalTime;
    /**  */
    private Long arrivedBy;
    /**  */
    private Long stockInId;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getArrivalNo() { return arrivalNo; }
    public void setArrivalNo(String arrivalNo) { this.arrivalNo = arrivalNo; }
    public Long getPurchaseId() { return purchaseId; }
    public void setPurchaseId(Long purchaseId) { this.purchaseId = purchaseId; }
    public Long getPurchaseItemId() { return purchaseItemId; }
    public void setPurchaseItemId(Long purchaseItemId) { this.purchaseItemId = purchaseItemId; }
    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }
    public Long getAreaId() { return areaId; }
    public void setAreaId(Long areaId) { this.areaId = areaId; }
    public BigDecimal getArrivalQty() { return arrivalQty; }
    public void setArrivalQty(BigDecimal arrivalQty) { this.arrivalQty = arrivalQty; }
    public BigDecimal getLossQty() { return lossQty; }
    public void setLossQty(BigDecimal lossQty) { this.lossQty = lossQty; }
    public String getLossReason() { return lossReason; }
    public void setLossReason(String lossReason) { this.lossReason = lossReason; }
    public String getLossBearer() { return lossBearer; }
    public void setLossBearer(String lossBearer) { this.lossBearer = lossBearer; }
    public String getQualityResult() { return qualityResult; }
    public void setQualityResult(String qualityResult) { this.qualityResult = qualityResult; }
    public BigDecimal getRejectQty() { return rejectQty; }
    public void setRejectQty(BigDecimal rejectQty) { this.rejectQty = rejectQty; }
    public String getRejectReason() { return rejectReason; }
    public void setRejectReason(String rejectReason) { this.rejectReason = rejectReason; }
    public BigDecimal getInQty() { return inQty; }
    public void setInQty(BigDecimal inQty) { this.inQty = inQty; }
    public BigDecimal getSettleQty() { return settleQty; }
    public void setSettleQty(BigDecimal settleQty) { this.settleQty = settleQty; }
    public BigDecimal getUnitCost() { return unitCost; }
    public void setUnitCost(BigDecimal unitCost) { this.unitCost = unitCost; }
    public Date getArrivalTime() { return arrivalTime; }
    public void setArrivalTime(Date arrivalTime) { this.arrivalTime = arrivalTime; }
    public Long getArrivedBy() { return arrivedBy; }
    public void setArrivedBy(Long arrivedBy) { this.arrivedBy = arrivedBy; }
    public Long getStockInId() { return stockInId; }
    public void setStockInId(Long stockInId) { this.stockInId = stockInId; }

    /* ===== 展示用派生字段 ===== */
    private String productName;
    private String areaName;
    private String supplierName;
    private String purchaseNo;

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public String getAreaName() { return areaName; }
    public void setAreaName(String areaName) { this.areaName = areaName; }
    public String getSupplierName() { return supplierName; }
    public void setSupplierName(String supplierName) { this.supplierName = supplierName; }
    public String getPurchaseNo() { return purchaseNo; }
    public void setPurchaseNo(String purchaseNo) { this.purchaseNo = purchaseNo; }
}
