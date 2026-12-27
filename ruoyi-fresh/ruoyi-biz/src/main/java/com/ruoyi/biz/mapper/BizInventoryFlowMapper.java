package com.ruoyi.biz.mapper;

import com.ruoyi.biz.domain.entity.BizInventoryFlow;
import java.util.List;
import org.apache.ibatis.annotations.Param;

/**
 * biz_inventory_flow Mapper（append-only，禁止 UPDATE/DELETE）
 */
public interface BizInventoryFlowMapper
{
    int insert(BizInventoryFlow entity);

    BizInventoryFlow selectById(Long id);
    java.util.List<BizInventoryFlow> selectList(@Param("bizNo") String bizNo,
                                                @Param("productId") Long productId,
                                                @Param("areaId") Long areaId,
                                                @Param("bizType") String bizType,
                                                @Param("beginTime") String beginTime,
                                                @Param("endTime") String endTime);
}
