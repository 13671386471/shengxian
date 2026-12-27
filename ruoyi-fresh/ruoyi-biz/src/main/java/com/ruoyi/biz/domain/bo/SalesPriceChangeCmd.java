package com.ruoyi.biz.domain.bo;

import java.math.BigDecimal;

/** 人工改价命令（留痕，阶段 3 / F-09） */
public class SalesPriceChangeCmd
{
    private String requestNo;
    private Long itemId;
    private BigDecimal salePrice;
    private String reason;
    public String getRequestNo() { return requestNo; }
    public void setRequestNo(String requestNo) { this.requestNo = requestNo; }
    public Long getItemId() { return itemId; }
    public void setItemId(Long itemId) { this.itemId = itemId; }
    public BigDecimal getSalePrice() { return salePrice; }
    public void setSalePrice(BigDecimal salePrice) { this.salePrice = salePrice; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
