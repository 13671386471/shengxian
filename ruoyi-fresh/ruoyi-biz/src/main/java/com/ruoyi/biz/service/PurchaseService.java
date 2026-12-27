package com.ruoyi.biz.service;

import java.util.List;
import com.ruoyi.biz.domain.bo.PurchaseCloseCmd;
import com.ruoyi.biz.domain.bo.PurchaseOrderSaveCmd;
import com.ruoyi.biz.domain.entity.BizPurchaseItem;
import com.ruoyi.biz.domain.entity.BizPurchaseOrder;

/** 采购单服务（阶段 2 / WBS B5） */
public interface PurchaseService
{
    List<BizPurchaseOrder> selectList(BizPurchaseOrder query);

    BizPurchaseOrder selectById(Long id);

    List<BizPurchaseItem> selectItems(Long purchaseId);

    List<BizPurchaseOrder> selectWaitArrival();

    /** 新增或编辑（仅 WAIT_ARRIVAL 可改），返回采购单 ID */
    Long save(PurchaseOrderSaveCmd cmd);

    void close(Long id, PurchaseCloseCmd cmd);

    int deleteById(Long id);

    /** 采购单状态机校验（设计文档 5.1），非法流转抛 B1002 */
    void assertTransition(String current, String target);
}
