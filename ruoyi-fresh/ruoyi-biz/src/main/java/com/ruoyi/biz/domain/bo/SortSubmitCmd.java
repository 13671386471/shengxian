package com.ruoyi.biz.domain.bo;

import java.util.List;

/** 分拣实出录入命令（阶段 3 / F-12） */
public class SortSubmitCmd
{
    private String requestNo;
    private List<SortSubmitItemCmd> items;
    public String getRequestNo() { return requestNo; }
    public void setRequestNo(String requestNo) { this.requestNo = requestNo; }
    public List<SortSubmitItemCmd> getItems() { return items; }
    public void setItems(List<SortSubmitItemCmd> items) { this.items = items; }
}
