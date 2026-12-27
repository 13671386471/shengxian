package com.ruoyi.biz.domain.bo;

/** 发货确认命令（阶段 3 / F-13，幂等 DELIVER） */
public class DeliverConfirmCmd
{
    private String requestNo;
    private Long salesId;
    private Long deliveryUserId;
    private String remark;
    public String getRequestNo() { return requestNo; }
    public void setRequestNo(String requestNo) { this.requestNo = requestNo; }
    public Long getSalesId() { return salesId; }
    public void setSalesId(Long salesId) { this.salesId = salesId; }
    public Long getDeliveryUserId() { return deliveryUserId; }
    public void setDeliveryUserId(Long deliveryUserId) { this.deliveryUserId = deliveryUserId; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
}
