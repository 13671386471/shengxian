package com.ruoyi.biz.service;
import java.util.List;
import com.ruoyi.biz.domain.bo.TransferCmd;
import com.ruoyi.biz.domain.entity.BizTransfer;
/** 内部调拨服务（阶段 4 / WBS B7） */
public interface TransferService {
    BizTransfer submit(TransferCmd cmd);
    BizTransfer selectById(Long id);
    List<BizTransfer> selectList(BizTransfer query);
}
