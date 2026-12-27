package com.ruoyi.biz.domain.bo;

import java.util.List;
import com.ruoyi.biz.domain.entity.BizPriceItem;
import com.ruoyi.biz.domain.entity.BizPricePlan;

/** 报价方案保存入参（方案头 + 商品报价明细） */
public class PricePlanSaveCmd extends BizPricePlan
{
    private static final long serialVersionUID = 1L;

    private List<BizPriceItem> items;

    public List<BizPriceItem> getItems() { return items; }
    public void setItems(List<BizPriceItem> items) { this.items = items; }
}
