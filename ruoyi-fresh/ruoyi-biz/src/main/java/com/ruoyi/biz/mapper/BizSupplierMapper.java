package com.ruoyi.biz.mapper;

import com.ruoyi.biz.domain.entity.BizSupplier;
import java.util.List;

/**
 * biz_supplier Mapper
 */
public interface BizSupplierMapper
{
    int insert(BizSupplier entity);
    BizSupplier selectById(Long id);
    List<BizSupplier> selectList(BizSupplier query);
    int update(BizSupplier entity);
    int deleteById(Long id);
}
