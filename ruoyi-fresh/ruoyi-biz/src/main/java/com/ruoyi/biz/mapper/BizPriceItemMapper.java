package com.ruoyi.biz.mapper;

import com.ruoyi.biz.domain.entity.BizPriceItem;
import java.util.List;
import org.apache.ibatis.annotations.Param;

/**
 * biz_price_item Mapper
 */
public interface BizPriceItemMapper
{
    int insert(BizPriceItem entity);
    BizPriceItem selectById(Long id);
    List<BizPriceItem> selectList(BizPriceItem query);
    int update(BizPriceItem entity);
    int deleteById(Long id);

    int deleteByPlanId(@Param("planId") Long planId);
    int insertBatch(@Param("list") List<BizPriceItem> list);
    java.util.Map<String, Object> matchPrice(@Param("customerId") Long customerId, @Param("productId") Long productId);
}
