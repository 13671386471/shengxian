package com.ruoyi.biz.domain.bo;

import java.math.BigDecimal;
import java.util.Date;

/** 收款登记命令（阶段 3 / F-14，幂等 PAYMENT） */
public class PaymentReceiveCmd
{
    private String requestNo;
    private Long salesId;
    private BigDecimal amount;
    private String payMethod;
    private Date payTime;
    private String remark;
    public String getRequestNo() { return requestNo; }
    public void setRequestNo(String requestNo) { this.requestNo = requestNo; }
    public Long getSalesId() { return salesId; }
    public void setSalesId(Long salesId) { this.salesId = salesId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getPayMethod() { return payMethod; }
    public void setPayMethod(String payMethod) { this.payMethod = payMethod; }
    public Date getPayTime() { return payTime; }
    public void setPayTime(Date payTime) { this.payTime = payTime; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
}
