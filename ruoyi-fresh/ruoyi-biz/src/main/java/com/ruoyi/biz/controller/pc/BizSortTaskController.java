package com.ruoyi.biz.controller.pc;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.biz.domain.bo.SortSubmitCmd;
import com.ruoyi.biz.domain.bo.SortTaskGenerateCmd;
import com.ruoyi.biz.domain.entity.BizSortTask;
import com.ruoyi.biz.service.SortTaskService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;

/** 分拣任务 /api/pc/sortTask（阶段 3 / WBS B6） */
@RestController
@RequestMapping("/api/pc/sortTask")
public class BizSortTaskController extends BaseController
{
    @Autowired private SortTaskService sortTaskService;

    @PreAuthorize("@ss.hasPermi('biz:sort:add')")
    @PostMapping("/generate")
    public AjaxResult generate(@RequestBody SortTaskGenerateCmd cmd)
    {
        return success(sortTaskService.generate(cmd));
    }

    @PreAuthorize("@ss.hasPermi('biz:sort:list')")
    @GetMapping
    public TableDataInfo list(BizSortTask query)
    {
        startPage();
        List<BizSortTask> list = sortTaskService.selectList(query);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('biz:sort:list')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id)
    {
        return success(sortTaskService.selectById(id));
    }

    @PreAuthorize("@ss.hasPermi('biz:sort:submit')")
    @PostMapping("/{id}/submit")
    public AjaxResult submit(@PathVariable Long id, @RequestBody SortSubmitCmd cmd)
    {
        sortTaskService.submit(id, cmd);
        return success();
    }
}
