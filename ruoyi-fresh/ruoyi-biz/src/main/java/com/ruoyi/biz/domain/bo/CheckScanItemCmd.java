package com.ruoyi.biz.domain.bo;
import java.math.BigDecimal;
/** 扫码实盘累加明细 */
public class CheckScanItemCmd {
    private Long productId; private Long areaId; private BigDecimal qty;
    public Long getProductId(){return productId;} public void setProductId(Long v){productId=v;}
    public Long getAreaId(){return areaId;} public void setAreaId(Long v){areaId=v;}
    public BigDecimal getQty(){return qty;} public void setQty(BigDecimal v){qty=v;}
}
