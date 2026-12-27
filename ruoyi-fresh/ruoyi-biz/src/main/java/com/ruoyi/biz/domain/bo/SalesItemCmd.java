package com.ruoyi.biz.domain.bo;

import java.math.BigDecimal;

/** 销售订单明细录入命令（阶段 3） */
public class SalesItemCmd
{
    private Long productId;
    private BigDecimal orderQty;
    private String unit;
    private BigDecimal convertRate;
    private String spec;
    /** 人工改价时传入；为空则由报价三级匹配自动带出 */
    private BigDecimal salePrice;
    private String remark;

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }
    public BigDecimal getOrderQty() { return orderQty; }
    public void setOrderQty(BigDecimal orderQty) { this.orderQty = orderQty; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public BigDecimal getConvertRate() { return convertRate; }
    public void setConvertRate(BigDecimal convertRate) { this.convertRate = convertRate; }
    public String getSpec() { return spec; }
    public void setSpec(String spec) { this.spec = spec; }
    public BigDecimal getSalePrice() { return salePrice; }
    public void setSalePrice(BigDecimal salePrice) { this.salePrice = salePrice; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
}
