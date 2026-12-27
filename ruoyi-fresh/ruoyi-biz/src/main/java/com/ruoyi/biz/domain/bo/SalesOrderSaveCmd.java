package com.ruoyi.biz.domain.bo;

import java.math.BigDecimal;
import java.util.List;

/** 销售订单开单/编辑命令（PC 后台与小程序共用，阶段 3） */
public class SalesOrderSaveCmd
{
    private String requestNo;
    private Long id;
    private Long customerId;
    private String orderDate;
    private String deliveryDate;
    private Long deliveryUserId;
    private BigDecimal discountAmount = BigDecimal.ZERO;
    /** MINI / PC；服务端按调用来源强制覆盖，不接受客户端伪造 */
    private String source;
    private String remark;
    private List<SalesItemCmd> items;

    public String getRequestNo() { return requestNo; }
    public void setRequestNo(String requestNo) { this.requestNo = requestNo; }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public String getOrderDate() { return orderDate; }
    public void setOrderDate(String orderDate) { this.orderDate = orderDate; }
    public String getDeliveryDate() { return deliveryDate; }
    public void setDeliveryDate(String deliveryDate) { this.deliveryDate = deliveryDate; }
    public Long getDeliveryUserId() { return deliveryUserId; }
    public void setDeliveryUserId(Long deliveryUserId) { this.deliveryUserId = deliveryUserId; }
    public BigDecimal getDiscountAmount() { return discountAmount; }
    public void setDiscountAmount(BigDecimal discountAmount) { this.discountAmount = discountAmount; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public List<SalesItemCmd> getItems() { return items; }
    public void setItems(List<SalesItemCmd> items) { this.items = items; }
}
