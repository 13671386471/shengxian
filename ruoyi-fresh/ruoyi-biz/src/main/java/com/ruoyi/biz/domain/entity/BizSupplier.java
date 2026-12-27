package com.ruoyi.biz.domain.entity;

import com.ruoyi.common.core.domain.BaseEntity;

/**
 * biz_supplier 对应实体（由 biz_schema.sql 生成骨架）
 */
public class BizSupplier extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /**  */
    private Long id;
    /**  */
    private String name;
    /**  */
    private String contact;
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
    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
