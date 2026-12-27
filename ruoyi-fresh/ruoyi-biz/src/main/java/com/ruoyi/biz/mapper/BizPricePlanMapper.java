package com.ruoyi.biz.mapper;

import com.ruoyi.biz.domain.entity.BizPricePlan;
import java.util.List;

/**
 * biz_price_plan Mapper
 */
public interface BizPricePlanMapper
{
    int insert(BizPricePlan entity);
    BizPricePlan selectById(Long id);
    List<BizPricePlan> selectList(BizPricePlan query);
    int update(BizPricePlan entity);
    int deleteById(Long id);
}
