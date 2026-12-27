package com.ruoyi.biz.domain.entity;

import com.ruoyi.common.core.domain.BaseEntity;

/**
 * biz_customer 对应实体（由 biz_schema.sql 生成骨架）
 */
public class BizCustomer extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /**  */
    private Long id;
    /**  */
    private String name;
    /**  */
    private String level;
    /**  */
    private Integer creditDays;
    /**  */
    private String creditStartBasis;
    /**  */
    private Long pricePlanId;
    /**  */
    private Long salesmanId;
    /**  */
    private Long routeId;
    /**  */
    private String phone;
    /**  */
    private String address;
    /**  */
    private String status;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }
    public Integer getCreditDays() { return creditDays; }
    public void setCreditDays(Integer creditDays) { this.creditDays = creditDays; }
    public String getCreditStartBasis() { return creditStartBasis; }
    public void setCreditStartBasis(String creditStartBasis) { this.creditStartBasis = creditStartBasis; }
    public Long getPricePlanId() { return pricePlanId; }
    public void setPricePlanId(Long pricePlanId) { this.pricePlanId = pricePlanId; }
    public Long getSalesmanId() { return salesmanId; }
    public void setSalesmanId(Long salesmanId) { this.salesmanId = salesmanId; }
    public Long getRouteId() { return routeId; }
    public void setRouteId(Long routeId) { this.routeId = routeId; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
