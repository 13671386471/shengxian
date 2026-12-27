package com.ruoyi.biz.domain.bo;
import java.math.BigDecimal;
/** 库区间调拨命令（阶段 4 / F-16） */
public class TransferCmd {
    private String requestNo; private Long productId; private Long fromAreaId; private Long toAreaId;
    private BigDecimal qty; private String remark;
    public String getRequestNo(){return requestNo;} public void setRequestNo(String v){requestNo=v;}
    public Long getProductId(){return productId;} public void setProductId(Long v){productId=v;}
    public Long getFromAreaId(){return fromAreaId;} public void setFromAreaId(Long v){fromAreaId=v;}
    public Long getToAreaId(){return toAreaId;} public void setToAreaId(Long v){toAreaId=v;}
    public BigDecimal getQty(){return qty;} public void setQty(BigDecimal v){qty=v;}
    public String getRemark(){return remark;} public void setRemark(String v){remark=v;}
}
