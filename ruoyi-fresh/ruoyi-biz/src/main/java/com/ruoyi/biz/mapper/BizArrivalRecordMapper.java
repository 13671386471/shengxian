package com.ruoyi.biz.mapper;

import com.ruoyi.biz.domain.entity.BizArrivalRecord;
import java.util.List;

/** 到货登记 Mapper（提交后不可改删，故不提供 update/delete） */
public interface BizArrivalRecordMapper
{
    int insert(BizArrivalRecord entity);

    BizArrivalRecord selectById(Long id);

    List<BizArrivalRecord> selectList(BizArrivalRecord query);

    List<BizArrivalRecord> selectByPurchaseId(Long purchaseId);

    /** 仅回填生成的入库单 ID */
    int updateStockInId(BizArrivalRecord entity);
}
