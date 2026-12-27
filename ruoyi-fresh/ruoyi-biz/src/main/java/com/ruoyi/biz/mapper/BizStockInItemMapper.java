package com.ruoyi.biz.mapper;

import com.ruoyi.biz.domain.entity.BizStockInItem;
import java.util.List;

/** 入库单明细 Mapper */
public interface BizStockInItemMapper
{
    int insert(BizStockInItem entity);

    List<BizStockInItem> selectByStockInId(Long stockInId);
}
