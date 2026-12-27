package com.ruoyi.biz.domain.bo;

import java.util.List;

/** 分拣任务生成与预占命令（阶段 3） */
public class SortTaskGenerateCmd
{
    private String requestNo;
    private String deliveryDate;
    private Long deliveryUserId;
    private Long sortUserId;
    private List<Long> orderIds;
    public String getRequestNo() { return requestNo; }
    public void setRequestNo(String requestNo) { this.requestNo = requestNo; }
    public String getDeliveryDate() { return deliveryDate; }
    public void setDeliveryDate(String deliveryDate) { this.deliveryDate = deliveryDate; }
    public Long getDeliveryUserId() { return deliveryUserId; }
    public void setDeliveryUserId(Long deliveryUserId) { this.deliveryUserId = deliveryUserId; }
    public Long getSortUserId() { return sortUserId; }
    public void setSortUserId(Long sortUserId) { this.sortUserId = sortUserId; }
    public List<Long> getOrderIds() { return orderIds; }
    public void setOrderIds(List<Long> orderIds) { this.orderIds = orderIds; }
}
