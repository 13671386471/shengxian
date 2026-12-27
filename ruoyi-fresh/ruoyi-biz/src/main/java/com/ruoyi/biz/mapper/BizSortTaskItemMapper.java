package com.ruoyi.biz.mapper;

import java.math.BigDecimal;
import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.biz.domain.entity.BizSortTaskItem;

/** 分拣任务明细 Mapper（阶段 3 / WBS B6） */
public interface BizSortTaskItemMapper
{
    int insert(BizSortTaskItem entity);
    List<BizSortTaskItem> selectByTaskId(Long taskId);
    List<BizSortTaskItem> selectBySalesItemIds(@Param("ids") List<Long> ids);
    int updateActual(@Param("id") Long id, @Param("actualBaseQty") BigDecimal actualBaseQty,
                     @Param("diffBaseQty") BigDecimal diffBaseQty, @Param("updateBy") String updateBy);
}
