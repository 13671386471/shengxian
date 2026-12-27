package com.ruoyi.biz.domain.bo;

/** 对账单生成入参（阶段 5 / F-22） */
public class StatementGenerateCmd
{
    private Long customerId;
    private String period;
    private String requestNo;

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public String getPeriod() { return period; }
    public void setPeriod(String period) { this.period = period; }
    public String getRequestNo() { return requestNo; }
    public void setRequestNo(String requestNo) { this.requestNo = requestNo; }
}
