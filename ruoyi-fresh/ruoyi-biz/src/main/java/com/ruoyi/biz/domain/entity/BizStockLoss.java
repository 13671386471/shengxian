package com.ruoyi.biz.domain.entity;

import com.ruoyi.common.core.domain.BaseEntity;
import java.math.BigDecimal;

/**
 * biz_stock_loss 对应实体（由 biz_schema.sql 生成骨架）
 */
public class BizStockLoss extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /**  */
    private Long id;
    /**  */
    private String lossNo;
    /**  */
    private Long productId;
    /**  */
    private Long areaId;
    /**  */
    private BigDecimal lossQty;
    /**  */
    private String lossReason;
    /**  */
    private String lossStage;
    /**  */
    private Long operatorId;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getLossNo() { return lossNo; }
    public void setLossNo(String lossNo) { this.lossNo = lossNo; }
    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }
    public Long getAreaId() { return areaId; }
    public void setAreaId(Long areaId) { this.areaId = areaId; }
    public BigDecimal getLossQty() { return lossQty; }
    public void setLossQty(BigDecimal lossQty) { this.lossQty = lossQty; }
    public String getLossReason() { return lossReason; }
    public void setLossReason(String lossReason) { this.lossReason = lossReason; }
    public String getLossStage() { return lossStage; }
    public void setLossStage(String lossStage) { this.lossStage = lossStage; }
    public Long getOperatorId() { return operatorId; }
    public void setOperatorId(Long operatorId) { this.operatorId = operatorId; }

    private String productName; private String baseUnit; private String areaName;
    public String getProductName(){return productName;} public void setProductName(String v){productName=v;}
    public String getBaseUnit(){return baseUnit;} public void setBaseUnit(String v){baseUnit=v;}
    public String getAreaName(){return areaName;} public void setAreaName(String v){areaName=v;}
}
