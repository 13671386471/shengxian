package com.ruoyi.biz.controller.pc;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.biz.domain.bo.DeliverConfirmCmd;
import com.ruoyi.biz.domain.entity.BizStockOut;
import com.ruoyi.biz.service.StockOutService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;

/** 发货确认与销售出库单 /api/pc/stockOut（阶段 3 / WBS B6） */
@RestController
@RequestMapping("/api/pc/stockOut")
public class BizStockOutController extends BaseController
{
    @Autowired private StockOutService stockOutService;

    @PreAuthorize("@ss.hasPermi('biz:stockOut:confirm')")
    @PostMapping("/confirm")
    public AjaxResult confirm(@RequestBody DeliverConfirmCmd cmd)
    {
        return success(stockOutService.confirm(cmd));
    }

    @PreAuthorize("@ss.hasPermi('biz:stockOut:list')")
    @GetMapping
    public TableDataInfo list(BizStockOut query)
    {
        startPage();
        List<BizStockOut> list = stockOutService.selectList(query);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('biz:stockOut:list')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id)
    {
        return success(stockOutService.selectById(id));
    }
}
