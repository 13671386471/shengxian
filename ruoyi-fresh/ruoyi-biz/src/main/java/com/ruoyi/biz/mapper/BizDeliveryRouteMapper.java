package com.ruoyi.biz.mapper;

import com.ruoyi.biz.domain.entity.BizDeliveryRoute;

/**
 * biz_delivery_route Mapper 骨架
 */
public interface BizDeliveryRouteMapper
{
    int insert(BizDeliveryRoute entity);
    BizDeliveryRoute selectById(Long id);
}
