package com.ruoyi.biz.domain.entity;

import com.ruoyi.common.core.domain.BaseEntity;
import java.math.BigDecimal;

/**
 * biz_price_item 对应实体（由 biz_schema.sql 生成骨架）
 */
public class BizPriceItem extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /**  */
    private Long id;
    /**  */
    private Long planId;
    /**  */
    private Long productId;
    /**  */
    private BigDecimal salePrice;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getPlanId() { return planId; }
    public void setPlanId(Long planId) { this.planId = planId; }
    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }
    public BigDecimal getSalePrice() { return salePrice; }
    public void setSalePrice(BigDecimal salePrice) { this.salePrice = salePrice; }
}
