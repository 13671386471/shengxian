package com.ruoyi.biz.domain.bo;
import java.util.List;
/** 扫码盘点批量提交命令（幂等 SCAN_CHECK，弱网重试沿用原 requestNo） */
public class CheckScanSubmitCmd {
    private String requestNo; private Long checkId; private List<CheckScanItemCmd> items;
    public String getRequestNo(){return requestNo;} public void setRequestNo(String v){requestNo=v;}
    public Long getCheckId(){return checkId;} public void setCheckId(Long v){checkId=v;}
    public List<CheckScanItemCmd> getItems(){return items;} public void setItems(List<CheckScanItemCmd> v){items=v;}
}
