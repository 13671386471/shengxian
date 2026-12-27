package com.ruoyi.biz.service;

import java.util.List;
import com.ruoyi.biz.domain.bo.DeliverConfirmCmd;
import com.ruoyi.biz.domain.entity.BizStockOut;

/** 发货确认与销售出库单（阶段 3 / WBS B6） */
public interface StockOutService
{
    /** 同事务：释放锁定 + 扣实物 + 重算应收 + 生成 CK 出库单（幂等 DELIVER） */
    BizStockOut confirm(DeliverConfirmCmd cmd);

    BizStockOut selectById(Long id);

    List<BizStockOut> selectList(BizStockOut query);
}
