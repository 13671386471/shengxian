package com.ruoyi.biz.domain.entity;

import com.ruoyi.common.core.domain.BaseEntity;

/**
 * biz_operation_log 对应实体（由 biz_schema.sql 生成骨架）
 */
public class BizOperationLog extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /**  */
    private Long id;
    /**  */
    private Long operatorId;
    /**  */
    private String bizType;
    /**  */
    private String bizNo;
    /**  */
    private String action;
    /**  */
    private String detail;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getOperatorId() { return operatorId; }
    public void setOperatorId(Long operatorId) { this.operatorId = operatorId; }
    public String getBizType() { return bizType; }
    public void setBizType(String bizType) { this.bizType = bizType; }
    public String getBizNo() { return bizNo; }
    public void setBizNo(String bizNo) { this.bizNo = bizNo; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public String getDetail() { return detail; }
    public void setDetail(String detail) { this.detail = detail; }
}
