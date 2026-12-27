package com.ruoyi.biz.domain.entity;

import com.ruoyi.common.core.domain.BaseEntity;
import java.math.BigDecimal;
import java.util.Date;

/**
 * biz_purchase_order 对应实体（由 biz_schema.sql 生成骨架）
 */
public class BizPurchaseOrder extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /**  */
    private Long id;
    /**  */
    private String orderNo;
    /**  */
    private Long supplierId;
    /**  */
    private Long purchaserId;
    /**  */
    private Date orderTime;
    /**  */
    private String status;
    /**  */
    private String closeReason;
    /**  */
    private BigDecimal totalAmount;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getOrderNo() { return orderNo; }
    public void setOrderNo(String orderNo) { this.orderNo = orderNo; }
    public Long getSupplierId() { return supplierId; }
    public void setSupplierId(Long supplierId) { this.supplierId = supplierId; }
    public Long getPurchaserId() { return purchaserId; }
    public void setPurchaserId(Long purchaserId) { this.purchaserId = purchaserId; }
    public Date getOrderTime() { return orderTime; }
    public void setOrderTime(Date orderTime) { this.orderTime = orderTime; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getCloseReason() { return closeReason; }
    public void setCloseReason(String closeReason) { this.closeReason = closeReason; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

    /* ===== 展示用派生字段（非表字段，供列表/小程序任务） ===== */
    private String supplierName;
    private BigDecimal totalArrivedBaseQty;
    private BigDecimal totalInBaseQty;
    private BigDecimal remainBaseQty;
    private Integer itemCount;

    public String getSupplierName() { return supplierName; }
    public void setSupplierName(String supplierName) { this.supplierName = supplierName; }
    public BigDecimal getTotalArrivedBaseQty() { return totalArrivedBaseQty; }
    public void setTotalArrivedBaseQty(BigDecimal totalArrivedBaseQty) { this.totalArrivedBaseQty = totalArrivedBaseQty; }
    public BigDecimal getTotalInBaseQty() { return totalInBaseQty; }
    public void setTotalInBaseQty(BigDecimal totalInBaseQty) { this.totalInBaseQty = totalInBaseQty; }
    public BigDecimal getRemainBaseQty() { return remainBaseQty; }
    public void setRemainBaseQty(BigDecimal remainBaseQty) { this.remainBaseQty = remainBaseQty; }
    public Integer getItemCount() { return itemCount; }
    public void setItemCount(Integer itemCount) { this.itemCount = itemCount; }
}
