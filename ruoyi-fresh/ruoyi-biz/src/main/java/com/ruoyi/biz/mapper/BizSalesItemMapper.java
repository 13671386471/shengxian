package com.ruoyi.biz.mapper;

import java.math.BigDecimal;
import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.biz.domain.entity.BizSalesItem;

/** 销售明细 Mapper（阶段 3 / WBS B6） */
public interface BizSalesItemMapper
{
    int insert(BizSalesItem entity);
    int insertBatch(@Param("list") List<BizSalesItem> list);
    BizSalesItem selectById(Long id);
    BizSalesItem selectForUpdate(Long id);
    List<BizSalesItem> selectBySalesId(Long salesId);
    /** 存在锁定量且订单处于未发货态的明细（超时释放任务用） */
    List<BizSalesItem> selectLockedTimeout(@Param("statuses") List<String> statuses,
                                           @Param("hours") int hours);
    int update(BizSalesItem entity);
    int updateActual(@Param("id") Long id, @Param("actualQty") BigDecimal actualQty,
                     @Param("actualBaseQty") BigDecimal actualBaseQty,
                     @Param("lineAmount") BigDecimal lineAmount, @Param("updateBy") String updateBy);
    int updateLock(@Param("id") Long id, @Param("lockedQty") BigDecimal lockedQty,
                   @Param("lockAreaId") Long lockAreaId, @Param("updateBy") String updateBy);
    int deleteBySalesId(Long salesId);
}
