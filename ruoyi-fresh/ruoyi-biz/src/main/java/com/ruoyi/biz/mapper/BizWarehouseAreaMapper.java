package com.ruoyi.biz.mapper;

import com.ruoyi.biz.domain.entity.BizWarehouseArea;
import java.util.List;

/**
 * biz_warehouse_area Mapper
 */
public interface BizWarehouseAreaMapper
{
    int insert(BizWarehouseArea entity);
    BizWarehouseArea selectById(Long id);
    List<BizWarehouseArea> selectList(BizWarehouseArea query);
    int update(BizWarehouseArea entity);
    int deleteById(Long id);

    int updateFrozen(@org.apache.ibatis.annotations.Param("id") Long id,
                     @org.apache.ibatis.annotations.Param("frozen") String frozen,
                     @org.apache.ibatis.annotations.Param("updateBy") String updateBy);
}
