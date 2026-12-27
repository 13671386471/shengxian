package com.ruoyi.biz.service;

import java.util.List;
import java.util.Map;
import com.ruoyi.biz.domain.bo.PricePlanSaveCmd;
import com.ruoyi.biz.domain.entity.BizPricePlan;

/** 报价方案、明细与三级匹配（F-02、F-03） */
public interface PricePlanService
{
    List<BizPricePlan> selectList(BizPricePlan query);
    PricePlanSaveCmd selectById(Long id);
    int insert(PricePlanSaveCmd entity);
    int update(PricePlanSaveCmd entity);
    int deleteById(Long id);
    Map<String, Object> matchPrice(Long customerId, Long productId);
}
