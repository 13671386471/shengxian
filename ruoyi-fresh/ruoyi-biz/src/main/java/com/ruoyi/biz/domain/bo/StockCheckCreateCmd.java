package com.ruoyi.biz.domain.bo;
import java.util.List;
/** 创建盘点任务命令（阶段 4 / F-17） */
public class StockCheckCreateCmd {
    private String requestNo; private List<Long> areaIds; private Long productId;
    private Long parentCheckId; private String remark;
    public String getRequestNo(){return requestNo;} public void setRequestNo(String v){requestNo=v;}
    public List<Long> getAreaIds(){return areaIds;} public void setAreaIds(List<Long> v){areaIds=v;}
    public Long getProductId(){return productId;} public void setProductId(Long v){productId=v;}
    public Long getParentCheckId(){return parentCheckId;} public void setParentCheckId(Long v){parentCheckId=v;}
    public String getRemark(){return remark;} public void setRemark(String v){remark=v;}
}
