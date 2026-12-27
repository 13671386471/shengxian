package com.ruoyi.biz.service;
import java.util.List;
import com.ruoyi.biz.domain.bo.StockLossCmd;
import com.ruoyi.biz.domain.entity.BizStockLoss;
/** 报损单服务（阶段 4 / WBS B7） */
public interface StockLossService {
    BizStockLoss submit(StockLossCmd cmd);
    BizStockLoss selectById(Long id);
    List<BizStockLoss> selectList(BizStockLoss query);
}
