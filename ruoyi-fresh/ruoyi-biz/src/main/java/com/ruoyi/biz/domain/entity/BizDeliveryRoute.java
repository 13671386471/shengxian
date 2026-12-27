package com.ruoyi.biz.domain.entity;

import com.ruoyi.common.core.domain.BaseEntity;

/**
 * biz_delivery_route 对应实体（由 biz_schema.sql 生成骨架）
 */
public class BizDeliveryRoute extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /**  */
    private Long id;
    /**  */
    private String name;
    /**  */
    private Integer sortNo;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Integer getSortNo() { return sortNo; }
    public void setSortNo(Integer sortNo) { this.sortNo = sortNo; }
}
