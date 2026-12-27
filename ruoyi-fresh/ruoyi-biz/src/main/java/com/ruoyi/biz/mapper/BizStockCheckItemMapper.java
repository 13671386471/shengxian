package com.ruoyi.biz.mapper;

import java.math.BigDecimal;
import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.biz.domain.entity.BizStockCheckItem;

/** 盘点明细 Mapper（阶段 4 / WBS B7） */
public interface BizStockCheckItemMapper
{
    int insert(BizStockCheckItem entity);
    int insertBatch(@Param("list") List<BizStockCheckItem> list);
    List<BizStockCheckItem> selectByCheckId(Long checkId);
    BizStockCheckItem selectByCheckAndProduct(@Param("checkId") Long checkId,
                                              @Param("productId") Long productId,
                                              @Param("areaId") Long areaId);
    /** 累加实盘数（扫码多次累加，返回 0 表示明细不存在） */
    int addActual(@Param("id") Long id, @Param("delta") BigDecimal delta,
                  @Param("updateBy") String updateBy);
    int updateResult(@Param("id") Long id, @Param("actualQty") BigDecimal actualQty,
                     @Param("gainQty") BigDecimal gainQty, @Param("lossQty") BigDecimal lossQty,
                     @Param("updateBy") String updateBy);
}
