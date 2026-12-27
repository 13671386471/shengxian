package com.ruoyi.biz.domain.entity;

import com.ruoyi.common.core.domain.BaseEntity;
import java.util.Date;

/**
 * biz_sort_task 对应实体（由 biz_schema.sql 生成骨架）
 */
public class BizSortTask extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /**  */
    private Long id;
    /**  */
    private String taskNo;
    /**  */
    private Date sortDate;
    /**  */
    private Long sortUserId;
    /**  */
    private Long deliveryUserId;
    /**  */
    private String status;
    /**  */
    private Date sortTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTaskNo() { return taskNo; }
    public void setTaskNo(String taskNo) { this.taskNo = taskNo; }
    public Date getSortDate() { return sortDate; }
    public void setSortDate(Date sortDate) { this.sortDate = sortDate; }
    public Long getSortUserId() { return sortUserId; }
    public void setSortUserId(Long sortUserId) { this.sortUserId = sortUserId; }
    public Long getDeliveryUserId() { return deliveryUserId; }
    public void setDeliveryUserId(Long deliveryUserId) { this.deliveryUserId = deliveryUserId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Date getSortTime() { return sortTime; }
    public void setSortTime(Date sortTime) { this.sortTime = sortTime; }

    private Integer itemCount;
    private java.math.BigDecimal totalDiff;
    private java.util.List<com.ruoyi.biz.domain.entity.BizSortTaskItem> items;

    public Integer getItemCount() { return itemCount; }
    public void setItemCount(Integer itemCount) { this.itemCount = itemCount; }
    public java.math.BigDecimal getTotalDiff() { return totalDiff; }
    public void setTotalDiff(java.math.BigDecimal totalDiff) { this.totalDiff = totalDiff; }
    public java.util.List<com.ruoyi.biz.domain.entity.BizSortTaskItem> getItems() { return items; }
    public void setItems(java.util.List<com.ruoyi.biz.domain.entity.BizSortTaskItem> items) { this.items = items; }
}
