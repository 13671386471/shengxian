package com.ruoyi.biz.domain.entity;

import com.ruoyi.common.core.domain.BaseEntity;
import java.math.BigDecimal;

/**
 * biz_transfer 对应实体（由 biz_schema.sql 生成骨架）
 */
public class BizTransfer extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /**  */
    private Long id;
    /**  */
    private String transferNo;
    /**  */
    private Long productId;
    /**  */
    private Long fromAreaId;
    /**  */
    private Long toAreaId;
    /**  */
    private BigDecimal qty;
    /**  */
    private String status;
    /**  */
    private Long operatorId;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTransferNo() { return transferNo; }
    public void setTransferNo(String transferNo) { this.transferNo = transferNo; }
    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }
    public Long getFromAreaId() { return fromAreaId; }
    public void setFromAreaId(Long fromAreaId) { this.fromAreaId = fromAreaId; }
    public Long getToAreaId() { return toAreaId; }
    public void setToAreaId(Long toAreaId) { this.toAreaId = toAreaId; }
    public BigDecimal getQty() { return qty; }
    public void setQty(BigDecimal qty) { this.qty = qty; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Long getOperatorId() { return operatorId; }
    public void setOperatorId(Long operatorId) { this.operatorId = operatorId; }

    private String productName; private String baseUnit; private String fromAreaName; private String toAreaName;
    public String getProductName(){return productName;} public void setProductName(String v){productName=v;}
    public String getBaseUnit(){return baseUnit;} public void setBaseUnit(String v){baseUnit=v;}
    public String getFromAreaName(){return fromAreaName;} public void setFromAreaName(String v){fromAreaName=v;}
    public String getToAreaName(){return toAreaName;} public void setToAreaName(String v){toAreaName=v;}
}
