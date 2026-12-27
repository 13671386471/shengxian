package com.ruoyi.biz.domain.bo;

/** 采购单人工关闭命令（设计文档 5.1，必须填关闭原因） */
public class PurchaseCloseCmd
{
    private String requestNo;
    private String closeReason;

    public String getRequestNo() { return requestNo; }
    public void setRequestNo(String requestNo) { this.requestNo = requestNo; }
    public String getCloseReason() { return closeReason; }
    public void setCloseReason(String closeReason) { this.closeReason = closeReason; }
}
