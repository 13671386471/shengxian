package com.ruoyi.biz.controller.pc;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.biz.domain.bo.StockCheckCreateCmd;
import com.ruoyi.biz.domain.entity.BizStockCheck;
import com.ruoyi.biz.service.StockCheckService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
/** 盘点任务 /api/pc/stockCheck（阶段 4 / WBS B7） */
@RestController
@RequestMapping("/api/pc/stockCheck")
public class BizStockCheckController extends BaseController {
    @Autowired private StockCheckService stockCheckService;
    @PreAuthorize("@ss.hasPermi('biz:check:add')")
    @PostMapping
    public AjaxResult create(@RequestBody StockCheckCreateCmd cmd) { return success(stockCheckService.create(cmd)); }
    @PreAuthorize("@ss.hasPermi('biz:check:list')")
    @GetMapping
    public TableDataInfo list(BizStockCheck query) { startPage(); List<BizStockCheck> list=stockCheckService.selectList(query); return getDataTable(list); }
    @PreAuthorize("@ss.hasPermi('biz:check:list')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) { return success(stockCheckService.selectById(id)); }
    @PreAuthorize("@ss.hasPermi('biz:check:add')")
    @PostMapping("/{id}/submit")
    public AjaxResult submit(@PathVariable Long id, @RequestBody Map<String,String> body) { return success(stockCheckService.submit(id, body.get("requestNo"))); }
    @PreAuthorize("@ss.hasPermi('biz:check:add')")
    @PostMapping("/{id}/recheck")
    public AjaxResult recheck(@PathVariable Long id, @RequestBody Map<String,String> body) { return success(stockCheckService.recheck(id, body.get("requestNo"))); }
    @PreAuthorize("@ss.hasPermi('biz:check:add')")
    @PostMapping("/{id}/cancel")
    public AjaxResult cancel(@PathVariable Long id, @RequestBody(required=false) Map<String,String> body) {
        stockCheckService.cancel(id, body==null?null:body.get("requestNo")); return success();
    }
}
