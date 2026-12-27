package com.ruoyi.biz.controller.pc;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.biz.domain.entity.BizStockIn;
import com.ruoyi.biz.service.StockInService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;

/** 入库单详情 /api/pc/stockIn（阶段 2 / WBS B5，打印数据源） */
@RestController
@RequestMapping("/api/pc/stockIn")
public class BizStockInController extends BaseController
{
    @Autowired private StockInService stockInService;

    @PreAuthorize("@ss.hasPermi('biz:stockIn:list')")
    @GetMapping
    public TableDataInfo list(BizStockIn query)
    {
        startPage();
        List<BizStockIn> list = stockInService.selectList(query);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('biz:stockIn:list')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id)
    {
        return success(stockInService.selectById(id));
    }
}
