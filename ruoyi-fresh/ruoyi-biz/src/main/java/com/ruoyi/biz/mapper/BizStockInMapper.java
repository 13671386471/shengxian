package com.ruoyi.biz.mapper;

import com.ruoyi.biz.domain.entity.BizStockIn;
import java.util.List;

/** 入库单 Mapper（只读 + 由到货登记生成） */
public interface BizStockInMapper
{
    int insert(BizStockIn entity);

    BizStockIn selectById(Long id);

    List<BizStockIn> selectList(BizStockIn query);
}
