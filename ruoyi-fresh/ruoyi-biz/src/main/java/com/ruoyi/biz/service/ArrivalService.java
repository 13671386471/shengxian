package com.ruoyi.biz.service;

import java.util.List;
import com.ruoyi.biz.domain.bo.ArrivalSubmitDTO;
import com.ruoyi.biz.domain.entity.BizArrivalRecord;

/** 到货登记服务（设计文档 6.5，提交后不可改删） */
public interface ArrivalService
{
    /** 同事务：校验 → DH 到货单 → RK 入库单 → 库存变动 → 回写采购状态 */
    BizArrivalRecord submit(ArrivalSubmitDTO dto);

    BizArrivalRecord selectById(Long id);

    List<BizArrivalRecord> selectList(BizArrivalRecord query);

    List<BizArrivalRecord> selectByPurchaseId(Long purchaseId);
}
