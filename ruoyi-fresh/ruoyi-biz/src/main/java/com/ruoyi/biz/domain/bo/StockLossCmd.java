package com.ruoyi.biz.domain.bo;
import java.math.BigDecimal;
/** 报损单提交命令（阶段 4 / F-16） */
public class StockLossCmd {
    private String requestNo; private Long productId; private Long areaId; private BigDecimal lossQty;
    private String lossReason; private String lossStage; private String remark;
    public String getRequestNo(){return requestNo;} public void setRequestNo(String v){requestNo=v;}
    public Long getProductId(){return productId;} public void setProductId(Long v){productId=v;}
    public Long getAreaId(){return areaId;} public void setAreaId(Long v){areaId=v;}
    public BigDecimal getLossQty(){return lossQty;} public void setLossQty(BigDecimal v){lossQty=v;}
    public String getLossReason(){return lossReason;} public void setLossReason(String v){lossReason=v;}
    public String getLossStage(){return lossStage;} public void setLossStage(String v){lossStage=v;}
    public String getRemark(){return remark;} public void setRemark(String v){remark=v;}
}
