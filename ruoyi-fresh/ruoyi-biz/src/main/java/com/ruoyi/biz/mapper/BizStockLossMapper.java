package com.ruoyi.biz.mapper;

import java.util.List;
import com.ruoyi.biz.domain.entity.BizStockLoss;

/** 报损单 Mapper（阶段 4 / WBS B7） */
public interface BizStockLossMapper
{
    int insert(BizStockLoss entity);
    BizStockLoss selectById(Long id);
    List<BizStockLoss> selectList(BizStockLoss query);
}
