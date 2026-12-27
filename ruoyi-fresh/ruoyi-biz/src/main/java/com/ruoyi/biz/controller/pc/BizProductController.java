package com.ruoyi.biz.controller.pc;

import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.biz.domain.entity.BizProduct;
import com.ruoyi.biz.service.ProductService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;

/** 商品档案与条码标签 /api/pc/product */
@RestController
@RequestMapping("/api/pc/product")
public class BizProductController extends BaseController
{
    @Autowired
    private ProductService productService;

    @PreAuthorize("@ss.hasPermi('biz:product:list')")
    @GetMapping
    public TableDataInfo list(BizProduct query)
    {
        startPage();
        List<BizProduct> list = productService.selectList(query);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('biz:product:list')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id)
    {
        return success(productService.selectById(id));
    }

    @PreAuthorize("@ss.hasPermi('biz:product:list')")
    @PostMapping
    public AjaxResult add(@RequestBody BizProduct entity)
    {
        return toAjax(productService.insert(entity));
    }

    @PreAuthorize("@ss.hasPermi('biz:product:list')")
    @PutMapping
    public AjaxResult edit(@RequestBody BizProduct entity)
    {
        return toAjax(productService.update(entity));
    }

    @PreAuthorize("@ss.hasPermi('biz:product:list')")
    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id)
    {
        return toAjax(productService.deleteById(id));
    }

    @PreAuthorize("@ss.hasPermi('biz:product:barcode')")
    @PostMapping("/barcode/batch")
    public AjaxResult batchBarcode(@RequestBody List<Long> productIds)
    {
        return success(productService.batchBarcode(productIds));
    }
}
