package com.ruoyi.biz.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.biz.domain.entity.BizStockCheck;

/** 盘点单 Mapper（阶段 4 / WBS B7） */
public interface BizStockCheckMapper
{
    int insert(BizStockCheck entity);
    BizStockCheck selectById(Long id);
    List<BizStockCheck> selectList(BizStockCheck query);
    /** 小程序待盘任务 */
    List<BizStockCheck> selectChecking();
    int updateStatus(BizStockCheck entity);
}
