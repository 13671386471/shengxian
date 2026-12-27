package com.ruoyi.biz.mapper;

import java.util.List;
import com.ruoyi.biz.domain.entity.BizStockOutItem;

/** 销售出库单明细 Mapper（阶段 3 / WBS B6） */
public interface BizStockOutItemMapper
{
    int insert(BizStockOutItem entity);
    List<BizStockOutItem> selectByStockOutId(Long stockOutId);
}
