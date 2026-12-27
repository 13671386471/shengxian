package com.ruoyi.biz.domain.entity;

import com.ruoyi.common.core.domain.BaseEntity;
import java.math.BigDecimal;
import java.util.Date;

/**
 * biz_sales_order 对应实体（由 biz_schema.sql 生成骨架）
 */
public class BizSalesOrder extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /**  */
    private Long id;
    /**  */
    private String orderNo;
    /**  */
    private Long customerId;
    /**  */
    private Long salesmanId;
    /**  */
    private String source;
    /**  */
    private Date orderDate;
    /**  */
    private Date deliveryDate;
    /**  */
    private String status;
    /**  */
    private BigDecimal discountAmount;
    /**  */
    private BigDecimal receivableAmount;
    /**  */
    private String settlementStatus;
    /**  */
    private Long deliveryUserId;
    /**  */
    private Date deliverTime;
    /**  */
    private String deliveryRemark;
    /**  */
    private String cancelReason;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getOrderNo() { return orderNo; }
    public void setOrderNo(String orderNo) { this.orderNo = orderNo; }
    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public Long getSalesmanId() { return salesmanId; }
    public void setSalesmanId(Long salesmanId) { this.salesmanId = salesmanId; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public Date getOrderDate() { return orderDate; }
    public void setOrderDate(Date orderDate) { this.orderDate = orderDate; }
    public Date getDeliveryDate() { return deliveryDate; }
    public void setDeliveryDate(Date deliveryDate) { this.deliveryDate = deliveryDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public BigDecimal getDiscountAmount() { return discountAmount; }
    public void setDiscountAmount(BigDecimal discountAmount) { this.discountAmount = discountAmount; }
    public BigDecimal getReceivableAmount() { return receivableAmount; }
    public void setReceivableAmount(BigDecimal receivableAmount) { this.receivableAmount = receivableAmount; }
    public String getSettlementStatus() { return settlementStatus; }
    public void setSettlementStatus(String settlementStatus) { this.settlementStatus = settlementStatus; }
    public Long getDeliveryUserId() { return deliveryUserId; }
    public void setDeliveryUserId(Long deliveryUserId) { this.deliveryUserId = deliveryUserId; }
    public Date getDeliverTime() { return deliverTime; }
    public void setDeliverTime(Date deliverTime) { this.deliverTime = deliverTime; }
    public String getDeliveryRemark() { return deliveryRemark; }
    public void setDeliveryRemark(String deliveryRemark) { this.deliveryRemark = deliveryRemark; }
    public String getCancelReason() { return cancelReason; }
    public void setCancelReason(String cancelReason) { this.cancelReason = cancelReason; }

    /* 展示用派生字段（非表字段） */
    private String customerName;
    private Integer creditDays;
    private java.math.BigDecimal paidAmount;
    private java.math.BigDecimal unpaidAmount;
    private Integer itemCount;

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public Integer getCreditDays() { return creditDays; }
    public void setCreditDays(Integer creditDays) { this.creditDays = creditDays; }
    public java.math.BigDecimal getPaidAmount() { return paidAmount; }
    public void setPaidAmount(java.math.BigDecimal paidAmount) { this.paidAmount = paidAmount; }
    public java.math.BigDecimal getUnpaidAmount() { return unpaidAmount; }
    public void setUnpaidAmount(java.math.BigDecimal unpaidAmount) { this.unpaidAmount = unpaidAmount; }
    public Integer getItemCount() { return itemCount; }
    public void setItemCount(Integer itemCount) { this.itemCount = itemCount; }
    private java.util.List<com.ruoyi.biz.domain.entity.BizSalesItem> items;
    public java.util.List<com.ruoyi.biz.domain.entity.BizSalesItem> getItems() { return items; }
    public void setItems(java.util.List<com.ruoyi.biz.domain.entity.BizSalesItem> items) { this.items = items; }
}
