package com.ruoyi.biz.domain.entity;

import com.ruoyi.common.core.domain.BaseEntity;
import java.util.Date;

/**
 * biz_customer_wx 对应实体（由 biz_schema.sql 生成骨架）
 */
public class BizCustomerWx extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /**  */
    private Long id;
    /**  */
    private String openid;
    /**  */
    private String unionid;
    /**  */
    private Long customerId;
    /**  */
    private String phone;
    /**  */
    private String bindCode;
    /**  */
    private String bindStatus;
    /**  */
    private Date bindTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getOpenid() { return openid; }
    public void setOpenid(String openid) { this.openid = openid; }
    public String getUnionid() { return unionid; }
    public void setUnionid(String unionid) { this.unionid = unionid; }
    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getBindCode() { return bindCode; }
    public void setBindCode(String bindCode) { this.bindCode = bindCode; }
    public String getBindStatus() { return bindStatus; }
    public void setBindStatus(String bindStatus) { this.bindStatus = bindStatus; }
    public Date getBindTime() { return bindTime; }
    public void setBindTime(Date bindTime) { this.bindTime = bindTime; }
}
