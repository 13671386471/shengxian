package com.ruoyi.biz.controller.pc;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.biz.domain.bo.StatementGenerateCmd;
import com.ruoyi.biz.domain.entity.BizStatement;
import com.ruoyi.biz.service.StatementService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
/** 客户对账单 /api/pc/statement（阶段 5 / F-22 / D-03） */
@RestController
@RequestMapping("/api/pc/statement")
public class BizStatementController extends BaseController {
    @Autowired private StatementService statementService;
    @PreAuthorize("@ss.hasPermi('biz:statement:list')")
    @GetMapping
    public TableDataInfo list(BizStatement query) { startPage(); List<BizStatement> list=statementService.selectList(query); return getDataTable(list); }
    @PreAuthorize("@ss.hasPermi('biz:statement:list')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) { return success(statementService.selectById(id)); }
    @PreAuthorize("@ss.hasPermi('biz:statement:add')")
    @PostMapping("/generate")
    public AjaxResult generate(@RequestBody StatementGenerateCmd cmd) { return success(statementService.generate(cmd)); }
    @PreAuthorize("@ss.hasPermi('biz:statement:list')")
    @GetMapping("/byPeriod")
    public AjaxResult byPeriod(Long customerId,String period) { return success(statementService.selectByCustomerPeriod(customerId,period)); }
}
