package com.ruoyi.biz.domain.bo;

/** 订单取消命令（阶段 3） */
public class SalesOrderCancelCmd
{
    private String requestNo;
    private String cancelReason;
    public String getRequestNo() { return requestNo; }
    public void setRequestNo(String requestNo) { this.requestNo = requestNo; }
    public String getCancelReason() { return cancelReason; }
    public void setCancelReason(String cancelReason) { this.cancelReason = cancelReason; }
}
