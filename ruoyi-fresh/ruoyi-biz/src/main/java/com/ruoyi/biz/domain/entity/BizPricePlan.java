package com.ruoyi.biz.domain.entity;

import com.ruoyi.common.core.domain.BaseEntity;
import java.util.Date;

/**
 * biz_price_plan 对应实体（由 biz_schema.sql 生成骨架）
 */
public class BizPricePlan extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /**  */
    private Long id;
    /**  */
    private String name;
    /**  */
    private String targetType;
    /**  */
    private String targetId;
    /**  */
    private Date effectiveTime;
    /**  */
    private Date expireTime;
    /**  */
    private String status;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getTargetType() { return targetType; }
    public void setTargetType(String targetType) { this.targetType = targetType; }
    public String getTargetId() { return targetId; }
    public void setTargetId(String targetId) { this.targetId = targetId; }
    public Date getEffectiveTime() { return effectiveTime; }
    public void setEffectiveTime(Date effectiveTime) { this.effectiveTime = effectiveTime; }
    public Date getExpireTime() { return expireTime; }
    public void setExpireTime(Date expireTime) { this.expireTime = expireTime; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
