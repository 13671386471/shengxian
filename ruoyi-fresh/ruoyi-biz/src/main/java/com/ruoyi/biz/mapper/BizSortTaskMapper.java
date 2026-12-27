package com.ruoyi.biz.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.biz.domain.entity.BizSortTask;

/** 分拣任务 Mapper（阶段 3 / WBS B6） */
public interface BizSortTaskMapper
{
    int insert(BizSortTask entity);
    BizSortTask selectById(Long id);
    List<BizSortTask> selectList(BizSortTask query);
    List<BizSortTask> selectByUser(@Param("sortUserId") Long sortUserId);
    int update(BizSortTask entity);
    int updateStatus(BizSortTask entity);
}
