package com.ruoyi.biz.domain.entity;

import com.ruoyi.common.core.domain.BaseEntity;

/**
 * biz_warehouse_area 对应实体（由 biz_schema.sql 生成骨架）
 */
public class BizWarehouseArea extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /**  */
    private Long id;
    /**  */
    private String code;
    /**  */
    private String name;
    /**  */
    private String type;
    /**  */
    private String status;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    /** 盘点冻结标记 Y/N */
    private String frozen;
    public String getFrozen() { return frozen; }
    public void setFrozen(String frozen) { this.frozen = frozen; }
}
