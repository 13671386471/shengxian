package com.ruoyi.biz.controller.pc;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.biz.domain.entity.BizSupplier;
import com.ruoyi.biz.service.SupplierService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;

/** 供应商管理 /api/pc/supplier */
@RestController
@RequestMapping("/api/pc/supplier")
public class BizSupplierController extends BaseController
{
    @Autowired
    private SupplierService supplierService;

    @PreAuthorize("@ss.hasPermi('biz:supplier:list')")
    @GetMapping
    public TableDataInfo list(BizSupplier query)
    {
        startPage();
        List<BizSupplier> list = supplierService.selectList(query);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('biz:supplier:list')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id)
    {
        return success(supplierService.selectById(id));
    }

    @PreAuthorize("@ss.hasPermi('biz:supplier:list')")
    @PostMapping
    public AjaxResult add(@RequestBody BizSupplier entity)
    {
        return toAjax(supplierService.insert(entity));
    }

    @PreAuthorize("@ss.hasPermi('biz:supplier:list')")
    @PutMapping
    public AjaxResult edit(@RequestBody BizSupplier entity)
    {
        return toAjax(supplierService.update(entity));
    }

    @PreAuthorize("@ss.hasPermi('biz:supplier:list')")
    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id)
    {
        return toAjax(supplierService.deleteById(id));
    }
}
