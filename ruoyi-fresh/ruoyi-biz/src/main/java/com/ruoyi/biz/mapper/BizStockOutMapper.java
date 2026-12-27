package com.ruoyi.biz.mapper;

import java.util.List;
import com.ruoyi.biz.domain.entity.BizStockOut;

/** 销售出库单 Mapper（阶段 3 / WBS B6） */
public interface BizStockOutMapper
{
    int insert(BizStockOut entity);
    BizStockOut selectById(Long id);
    List<BizStockOut> selectList(BizStockOut query);
}
