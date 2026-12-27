package com.ruoyi.biz.domain.bo;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import com.ruoyi.biz.domain.entity.BizPurchaseItem;

/**
 * 采购单保存命令（含明细，阶段 2 / WBS B5）
 * 前端一次性提交表头与明细；明细的换算率、单位、单价均按录入单位快照保存。
 */
public class PurchaseOrderSaveCmd
{
    private Long id;
    private Long supplierId;
    private Long purchaserId;
    private Date orderTime;
    private String remark;
    private String requestNo;
    private BigDecimal totalAmount;
    private List<BizPurchaseItem> items;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getSupplierId() { return supplierId; }
    public void setSupplierId(Long supplierId) { this.supplierId = supplierId; }
    public Long getPurchaserId() { return purchaserId; }
    public void setPurchaserId(Long purchaserId) { this.purchaserId = purchaserId; }
    public Date getOrderTime() { return orderTime; }
    public void setOrderTime(Date orderTime) { this.orderTime = orderTime; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public String getRequestNo() { return requestNo; }
    public void setRequestNo(String requestNo) { this.requestNo = requestNo; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public List<BizPurchaseItem> getItems() { return items; }
    public void setItems(List<BizPurchaseItem> items) { this.items = items; }
}
