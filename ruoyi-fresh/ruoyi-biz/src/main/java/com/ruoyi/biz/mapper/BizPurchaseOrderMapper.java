package com.ruoyi.biz.mapper;

import com.ruoyi.biz.domain.entity.BizPurchaseOrder;
import java.util.List;

/** 采购单 Mapper（阶段 2 / WBS B5） */
public interface BizPurchaseOrderMapper
{
    int insert(BizPurchaseOrder entity);

    BizPurchaseOrder selectById(Long id);

    /** 行锁读取，供到货登记状态流转使用 */
    BizPurchaseOrder selectForUpdate(Long id);

    List<BizPurchaseOrder> selectList(BizPurchaseOrder query);

    /** 小程序待到货任务：仅未到齐且未关闭的采购单 */
    List<BizPurchaseOrder> selectWaitArrival();

    int update(BizPurchaseOrder entity);

    /** 仅更新状态与关闭原因（状态机校验后调用） */
    int updateStatus(BizPurchaseOrder entity);

    int deleteById(Long id);
}
