package com.ruoyi.biz.domain.bo;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 到货登记提交 DTO（设计文档 6.5）
 * 数量一律以「基本单位」计；inQty 由服务端按 arrivalQty - lossQty - rejectQty 计算，
 * 若前端传入则仅作一致性校验，不直接采信。
 */
public class ArrivalSubmitDTO
{
    /** 幂等请求号，前端点击后立即生成并冻结，重试沿用同一值 */
    private String requestNo;

    private Long purchaseItemId;
    private Long areaId;
    private BigDecimal arrivalQty;
    private BigDecimal lossQty;
    private String lossReason;
    private String lossBearer;
    /** QUALIFIED / UNQUALIFIED / CONCESSION / REJECT（字典 biz_quality_result） */
    private String qualityResult;
    private BigDecimal rejectQty;
    private String rejectReason;
    private BigDecimal inQty;
    private Date arrivalTime;
    private String remark;

    public String getRequestNo() { return requestNo; }
    public void setRequestNo(String requestNo) { this.requestNo = requestNo; }
    public Long getPurchaseItemId() { return purchaseItemId; }
    public void setPurchaseItemId(Long purchaseItemId) { this.purchaseItemId = purchaseItemId; }
    public Long getAreaId() { return areaId; }
    public void setAreaId(Long areaId) { this.areaId = areaId; }
    public BigDecimal getArrivalQty() { return arrivalQty; }
    public void setArrivalQty(BigDecimal arrivalQty) { this.arrivalQty = arrivalQty; }
    public BigDecimal getLossQty() { return lossQty; }
    public void setLossQty(BigDecimal lossQty) { this.lossQty = lossQty; }
    public String getLossReason() { return lossReason; }
    public void setLossReason(String lossReason) { this.lossReason = lossReason; }
    public String getLossBearer() { return lossBearer; }
    public void setLossBearer(String lossBearer) { this.lossBearer = lossBearer; }
    public String getQualityResult() { return qualityResult; }
    public void setQualityResult(String qualityResult) { this.qualityResult = qualityResult; }
    public BigDecimal getRejectQty() { return rejectQty; }
    public void setRejectQty(BigDecimal rejectQty) { this.rejectQty = rejectQty; }
    public String getRejectReason() { return rejectReason; }
    public void setRejectReason(String rejectReason) { this.rejectReason = rejectReason; }
    public BigDecimal getInQty() { return inQty; }
    public void setInQty(BigDecimal inQty) { this.inQty = inQty; }
    public Date getArrivalTime() { return arrivalTime; }
    public void setArrivalTime(Date arrivalTime) { this.arrivalTime = arrivalTime; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
}
