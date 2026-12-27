package com.ruoyi.biz.mapper;

import java.math.BigDecimal;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.biz.domain.entity.BizInventory;

/**
 * biz_inventory Mapper（库存行锁与乐观锁）
 */
public interface BizInventoryMapper
{
    int insert(BizInventory entity);

    BizInventory selectById(Long id);

    /** 行锁读取：必须命中唯一索引 uk_product_area_batch */
    BizInventory selectForUpdate(@Param("productId") Long productId,
                                 @Param("areaId") Long areaId,
                                 @Param("batchNo") String batchNo);

    /** 带 version 的乐观锁更新，影响行数为 0 表示并发冲突 */
    int updateQtyAndLock(@Param("id") Long id,
                         @Param("qty") BigDecimal qty,
                         @Param("lockQty") BigDecimal lockQty,
                         @Param("avgCost") BigDecimal avgCost,
                         @Param("version") Integer version);

    /** 无锁读取库存行（发货确认取移动加权成本、库存列表用） */
    BizInventory selectByProductArea(@Param("productId") Long productId,
                                     @Param("areaId") Long areaId,
                                     @Param("batchNo") String batchNo);

    java.util.List<BizInventory> selectList(@Param("productId") Long productId,
                                            @Param("areaId") Long areaId);

    /** 初始化库存行（version=0, qty=0, lock_qty=0） */
    int insertInitialRow(@Param("productId") Long productId,
                         @Param("areaId") Long areaId,
                         @Param("batchNo") String batchNo);
}
