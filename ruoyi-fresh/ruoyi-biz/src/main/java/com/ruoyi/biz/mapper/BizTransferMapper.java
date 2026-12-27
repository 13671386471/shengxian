package com.ruoyi.biz.mapper;

import java.util.List;
import com.ruoyi.biz.domain.entity.BizTransfer;

/** 内部调拨单 Mapper（阶段 4 / WBS B7） */
public interface BizTransferMapper
{
    int insert(BizTransfer entity);
    BizTransfer selectById(Long id);
    List<BizTransfer> selectList(BizTransfer query);
}
