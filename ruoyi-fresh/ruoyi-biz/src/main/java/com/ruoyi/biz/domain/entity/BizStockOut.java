package com.ruoyi.biz.domain.entity;

import com.ruoyi.common.core.domain.BaseEntity;
import java.math.BigDecimal;
import java.util.Date;

/**
 * biz_stock_out 对应实体（由 biz_schema.sql 生成骨架）
 */
public class BizStockOut extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /**  */
    private Long id;
    /**  */
    private String stockOutNo;
    /**  */
    private Long salesId;
    /**  */
    private Long customerId;
    /**  */
    private Date outTime;
    /**  */
    private Long operatorId;
    /**  */
    private BigDecimal totalAmount;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getStockOutNo() { return stockOutNo; }
    public void setStockOutNo(String stockOutNo) { this.stockOutNo = stockOutNo; }
    public Long getSalesId() { return salesId; }
    public void setSalesId(Long salesId) { this.salesId = salesId; }
    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public Date getOutTime() { return outTime; }
    public void setOutTime(Date outTime) { this.outTime = outTime; }
    public Long getOperatorId() { return operatorId; }
    public void setOperatorId(Long operatorId) { this.operatorId = operatorId; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

    private String customerName;
    private String orderNo;
    private java.util.List<com.ruoyi.biz.domain.entity.BizStockOutItem> items;

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getOrderNo() { return orderNo; }
    public void setOrderNo(String orderNo) { this.orderNo = orderNo; }
    public java.util.List<com.ruoyi.biz.domain.entity.BizStockOutItem> getItems() { return items; }
    public void setItems(java.util.List<com.ruoyi.biz.domain.entity.BizStockOutItem> items) { this.items = items; }
}
