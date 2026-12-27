package com.ruoyi.biz.mapper;

import com.ruoyi.biz.domain.entity.BizPurchaseItem;
import java.math.BigDecimal;
import java.util.List;
import org.apache.ibatis.annotations.Param;

/** 采购明细 Mapper（阶段 2 / WBS B5） */
public interface BizPurchaseItemMapper
{
    int insert(BizPurchaseItem entity);

    int insertBatch(@Param("list") List<BizPurchaseItem> list);

    BizPurchaseItem selectById(Long id);

    BizPurchaseItem selectForUpdate(Long id);

    List<BizPurchaseItem> selectByPurchaseId(Long purchaseId);

    int update(BizPurchaseItem entity);

    int deleteByPurchaseId(Long purchaseId);

    int deleteById(Long id);

    /** 原子累计到货/入库数量，WHERE 条件同时拦截超收（返回 0 即 B1004） */
    int increaseArrived(@Param("id") Long id,
                        @Param("arrivedDelta") BigDecimal arrivedDelta,
                        @Param("inDelta") BigDecimal inDelta,
                        @Param("updateBy") String updateBy);
}
