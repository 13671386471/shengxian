package com.ruoyi.biz.service;

import java.util.List;
import com.ruoyi.biz.domain.entity.BizStockIn;

/** 入库单查询服务（由到货登记生成，不提供修改/删除） */
public interface StockInService
{
    BizStockIn selectById(Long id);

    List<BizStockIn> selectList(BizStockIn query);
}
