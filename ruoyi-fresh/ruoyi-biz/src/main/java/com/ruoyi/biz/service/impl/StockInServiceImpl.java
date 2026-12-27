package com.ruoyi.biz.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.biz.domain.entity.BizStockIn;
import com.ruoyi.biz.mapper.BizStockInItemMapper;
import com.ruoyi.biz.mapper.BizStockInMapper;
import com.ruoyi.biz.service.StockInService;

/** 入库单查询（阶段 2 / WBS B5，打印与详情数据源） */
@Service
public class StockInServiceImpl implements StockInService
{
    @Autowired private BizStockInMapper stockInMapper;
    @Autowired private BizStockInItemMapper stockInItemMapper;

    @Override
    public BizStockIn selectById(Long id)
    {
        BizStockIn stockIn = stockInMapper.selectById(id);
        if (stockIn != null)
        {
            stockIn.setItems(stockInItemMapper.selectByStockInId(id));
        }
        return stockIn;
    }

    @Override
    public List<BizStockIn> selectList(BizStockIn query)
    {
        return stockInMapper.selectList(query);
    }
}
