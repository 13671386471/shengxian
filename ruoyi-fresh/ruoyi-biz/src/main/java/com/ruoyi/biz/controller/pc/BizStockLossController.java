package com.ruoyi.biz.controller.pc;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.biz.domain.bo.StockLossCmd;
import com.ruoyi.biz.domain.entity.BizStockLoss;
import com.ruoyi.biz.service.StockLossService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
/** 报损 /api/pc/stockLoss（阶段 4 / WBS B7） */
@RestController
@RequestMapping("/api/pc/stockLoss")
public class BizStockLossController extends BaseController {
    @Autowired private StockLossService stockLossService;
    @PreAuthorize("@ss.hasPermi('biz:loss:add')")
    @PostMapping
    public AjaxResult add(@RequestBody StockLossCmd cmd) { return success(stockLossService.submit(cmd)); }
    @PreAuthorize("@ss.hasPermi('biz:loss:list')")
    @GetMapping
    public TableDataInfo list(BizStockLoss query) { startPage(); List<BizStockLoss> list=stockLossService.selectList(query); return getDataTable(list); }
}
