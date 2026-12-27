package com.ruoyi.biz.domain.entity;

import com.ruoyi.common.core.domain.BaseEntity;
import java.math.BigDecimal;

/**
 * biz_sort_task_item 对应实体（由 biz_schema.sql 生成骨架）
 */
public class BizSortTaskItem extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /**  */
    private Long id;
    /**  */
    private Long taskId;
    /**  */
    private Long salesId;
    /**  */
    private Long salesItemId;
    /**  */
    private Long areaId;
    /**  */
    private BigDecimal orderBaseQty;
    /**  */
    private BigDecimal actualBaseQty;
    /**  */
    private BigDecimal diffBaseQty;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getTaskId() { return taskId; }
    public void setTaskId(Long taskId) { this.taskId = taskId; }
    public Long getSalesId() { return salesId; }
    public void setSalesId(Long salesId) { this.salesId = salesId; }
    public Long getSalesItemId() { return salesItemId; }
    public void setSalesItemId(Long salesItemId) { this.salesItemId = salesItemId; }
    public Long getAreaId() { return areaId; }
    public void setAreaId(Long areaId) { this.areaId = areaId; }
    public BigDecimal getOrderBaseQty() { return orderBaseQty; }
    public void setOrderBaseQty(BigDecimal orderBaseQty) { this.orderBaseQty = orderBaseQty; }
    public BigDecimal getActualBaseQty() { return actualBaseQty; }
    public void setActualBaseQty(BigDecimal actualBaseQty) { this.actualBaseQty = actualBaseQty; }
    public BigDecimal getDiffBaseQty() { return diffBaseQty; }
    public void setDiffBaseQty(BigDecimal diffBaseQty) { this.diffBaseQty = diffBaseQty; }

    private String productName;
    private String baseUnit;
    private String areaName;
    private String orderNo;
    private String customerName;

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public String getBaseUnit() { return baseUnit; }
    public void setBaseUnit(String baseUnit) { this.baseUnit = baseUnit; }
    public String getAreaName() { return areaName; }
    public void setAreaName(String areaName) { this.areaName = areaName; }
    public String getOrderNo() { return orderNo; }
    public void setOrderNo(String orderNo) { this.orderNo = orderNo; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    private String unit;
    private java.math.BigDecimal convertRate;
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public java.math.BigDecimal getConvertRate() { return convertRate; }
    public void setConvertRate(java.math.BigDecimal convertRate) { this.convertRate = convertRate; }
}
