package com.ruoyi.biz.domain.entity;

import com.ruoyi.common.core.domain.BaseEntity;
import java.util.Date;

/**
 * biz_stock_check 对应实体（由 biz_schema.sql 生成骨架）
 */
public class BizStockCheck extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /**  */
    private Long id;
    /**  */
    private String checkNo;
    /**  */
    private Long parentCheckId;
    /**  */
    private String isRecheck;
    /**  */
    private String status;
    /**  */
    private Long checkUserId;
    /**  */
    private Date submitTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCheckNo() { return checkNo; }
    public void setCheckNo(String checkNo) { this.checkNo = checkNo; }
    public Long getParentCheckId() { return parentCheckId; }
    public void setParentCheckId(Long parentCheckId) { this.parentCheckId = parentCheckId; }
    public String getIsRecheck() { return isRecheck; }
    public void setIsRecheck(String isRecheck) { this.isRecheck = isRecheck; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Long getCheckUserId() { return checkUserId; }
    public void setCheckUserId(Long checkUserId) { this.checkUserId = checkUserId; }
    public Date getSubmitTime() { return submitTime; }
    public void setSubmitTime(Date submitTime) { this.submitTime = submitTime; }

    private Integer itemCount; private java.math.BigDecimal totalGain; private java.math.BigDecimal totalLoss;
    private java.util.List<com.ruoyi.biz.domain.entity.BizStockCheckItem> items;
    public Integer getItemCount(){return itemCount;} public void setItemCount(Integer v){itemCount=v;}
    public java.math.BigDecimal getTotalGain(){return totalGain;} public void setTotalGain(java.math.BigDecimal v){totalGain=v;}
    public java.math.BigDecimal getTotalLoss(){return totalLoss;} public void setTotalLoss(java.math.BigDecimal v){totalLoss=v;}
    public java.util.List<com.ruoyi.biz.domain.entity.BizStockCheckItem> getItems(){return items;}
    public void setItems(java.util.List<com.ruoyi.biz.domain.entity.BizStockCheckItem> v){items=v;}
}
