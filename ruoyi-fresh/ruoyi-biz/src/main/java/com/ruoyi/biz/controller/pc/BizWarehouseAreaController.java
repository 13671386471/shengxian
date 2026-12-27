package com.ruoyi.biz.controller.pc;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.biz.domain.entity.BizWarehouseArea;
import com.ruoyi.biz.service.WarehouseAreaService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;

/** 库区管理 /api/pc/area */
@RestController
@RequestMapping("/api/pc/area")
public class BizWarehouseAreaController extends BaseController
{
    @Autowired
    private WarehouseAreaService areaService;

    @PreAuthorize("@ss.hasPermi('biz:area:list')")
    @GetMapping
    public TableDataInfo list(BizWarehouseArea query)
    {
        startPage();
        List<BizWarehouseArea> list = areaService.selectList(query);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('biz:area:list')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id)
    {
        return success(areaService.selectById(id));
    }

    @PreAuthorize("@ss.hasPermi('biz:area:list')")
    @PostMapping
    public AjaxResult add(@RequestBody BizWarehouseArea entity)
    {
        return toAjax(areaService.insert(entity));
    }

    @PreAuthorize("@ss.hasPermi('biz:area:list')")
    @PutMapping
    public AjaxResult edit(@RequestBody BizWarehouseArea entity)
    {
        return toAjax(areaService.update(entity));
    }

    @PreAuthorize("@ss.hasPermi('biz:area:list')")
    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id)
    {
        return toAjax(areaService.deleteById(id));
    }
}
