package com.ruoyi.biz.domain.entity;

import com.ruoyi.common.core.domain.BaseEntity;
import java.math.BigDecimal;

/**
 * biz_statement 对应实体（由 biz_schema.sql 生成骨架）
 */
public class BizStatement extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /**  */
    private Long id;
    /**  */
    private String statementNo;
    /**  */
    private Long customerId;
    /**  */
    private String period;
    /**  */
    private BigDecimal beginAmount;
    /**  */
    private BigDecimal occurredAmount;
    /**  */
    private BigDecimal receivedAmount;
    /**  */
    private BigDecimal endAmount;
    /**  */
    private Integer salesOrderCount;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getStatementNo() { return statementNo; }
    public void setStatementNo(String statementNo) { this.statementNo = statementNo; }
    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public String getPeriod() { return period; }
    public void setPeriod(String period) { this.period = period; }
    public BigDecimal getBeginAmount() { return beginAmount; }
    public void setBeginAmount(BigDecimal beginAmount) { this.beginAmount = beginAmount; }
    public BigDecimal getOccurredAmount() { return occurredAmount; }
    public void setOccurredAmount(BigDecimal occurredAmount) { this.occurredAmount = occurredAmount; }
    public BigDecimal getReceivedAmount() { return receivedAmount; }
    public void setReceivedAmount(BigDecimal receivedAmount) { this.receivedAmount = receivedAmount; }
    public BigDecimal getEndAmount() { return endAmount; }
    public void setEndAmount(BigDecimal endAmount) { this.endAmount = endAmount; }
    public Integer getSalesOrderCount() { return salesOrderCount; }
    public void setSalesOrderCount(Integer salesOrderCount) { this.salesOrderCount = salesOrderCount; }
    private String customerName;
    private Long salesmanId;
    private java.util.List<com.ruoyi.biz.domain.entity.BizStatementItem> items;
    public String getCustomerName(){return customerName;} public void setCustomerName(String v){customerName=v;}
    public Long getSalesmanId(){return salesmanId;} public void setSalesmanId(Long v){salesmanId=v;}
    public java.util.List<com.ruoyi.biz.domain.entity.BizStatementItem> getItems(){return items;}
    public void setItems(java.util.List<com.ruoyi.biz.domain.entity.BizStatementItem> v){items=v;}
}
