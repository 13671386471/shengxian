package com.ruoyi.biz.service;
import java.util.List;
import com.ruoyi.biz.domain.bo.CheckScanSubmitCmd;
import com.ruoyi.biz.domain.bo.StockCheckCreateCmd;
import com.ruoyi.biz.domain.entity.BizStockCheck;
import com.ruoyi.biz.domain.entity.BizStockCheckItem;
/** 盘点任务与扫码提交（阶段 4 / WBS B7、设计文档 6.8） */
public interface StockCheckService {
    /** 创建盘点单并生成账面快照，冻结涉及库区 */
    BizStockCheck create(StockCheckCreateCmd cmd);
    BizStockCheck selectById(Long id);
    List<BizStockCheck> selectList(BizStockCheck query);
    List<BizStockCheck> selectChecking();
    List<BizStockCheckItem> selectItems(Long checkId);
    /** 扫码实盘数累加（幂等 SCAN_CHECK，仅累加不产生盈亏） */
    int submitScan(CheckScanSubmitCmd cmd);
    /** 提交盘点：盈亏调整库存并写流水，解冻库区（幂等 CHECK） */
    BizStockCheck submit(Long checkId, String requestNo);
    /** 复盘另建单，原单不变 */
    BizStockCheck recheck(Long parentCheckId, String requestNo);
    void cancel(Long checkId, String requestNo);
}
