package com.ruoyi.biz.service;

import java.util.List;
import com.ruoyi.biz.domain.bo.SortSubmitCmd;
import com.ruoyi.biz.domain.bo.SortTaskGenerateCmd;
import com.ruoyi.biz.domain.entity.BizSortTask;
import com.ruoyi.biz.domain.entity.BizSortTaskItem;

/** 分拣任务服务（阶段 3 / WBS B6） */
public interface SortTaskService
{
    /** 按订单+配送日期+配送员生成 FJ 任务、预占库存（幂等） */
    BizSortTask generate(SortTaskGenerateCmd cmd);

    List<BizSortTask> selectList(BizSortTask query);

    BizSortTask selectById(Long id);

    List<BizSortTask> selectByUser(Long sortUserId);

    /** 录入实出数量，生成称重差异记录，SORTING -> WAIT_DELIVERY（幂等） */
    void submit(Long taskId, SortSubmitCmd cmd);

    List<BizSortTaskItem> selectItems(Long taskId);
}
