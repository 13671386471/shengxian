package com.ruoyi.biz.controller.pc;

import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.biz.domain.bo.SalesOrderCancelCmd;
import com.ruoyi.biz.domain.bo.SalesOrderSaveCmd;
import com.ruoyi.biz.domain.bo.SalesPriceChangeCmd;
import com.ruoyi.biz.domain.entity.BizSalesOrder;
import com.ruoyi.biz.service.SalesOrderService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;

/** 销售订单 /api/pc/salesOrder（阶段 3 / WBS B6） */
@RestController
@RequestMapping("/api/pc/salesOrder")
public class BizSalesOrderController extends BaseController
{
    @Autowired private SalesOrderService salesOrderService;

    @PreAuthorize("@ss.hasPermi('biz:sales:order:list')")
    @GetMapping
    public TableDataInfo list(BizSalesOrder query)
    {
        startPage();
        List<BizSalesOrder> list = salesOrderService.selectList(query);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('biz:sales:order:list')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id)
    {
        return success(salesOrderService.selectById(id));
    }

    @PreAuthorize("@ss.hasPermi('biz:sales:order:add')")
    @PostMapping
    public AjaxResult add(@RequestBody SalesOrderSaveCmd cmd)
    {
        return success(salesOrderService.create(cmd, "PC"));
    }

    @PreAuthorize("@ss.hasPermi('biz:sales:order:add')")
    @PutMapping
    public AjaxResult edit(@RequestBody SalesOrderSaveCmd cmd)
    {
        salesOrderService.update(cmd);
        return success();
    }

    /** 人工改价并留痕（F-09） */
    @PreAuthorize("@ss.hasPermi('biz:sales:order:add')")
    @PutMapping("/price")
    public AjaxResult changePrice(@RequestBody SalesPriceChangeCmd cmd)
    {
        salesOrderService.changePrice(cmd);
        return success();
    }

    @PreAuthorize("@ss.hasPermi('biz:sales:order:cancel')")
    @PostMapping("/{id}/cancel")
    public AjaxResult cancel(@PathVariable Long id, @RequestBody SalesOrderCancelCmd cmd)
    {
        salesOrderService.cancel(id, cmd);
        return success();
    }

    @PreAuthorize("@ss.hasPermi('biz:sales:order:add')")
    @PostMapping("/{id}/audit")
    public AjaxResult audit(@PathVariable Long id, @RequestBody Map<String, String> body)
    {
        salesOrderService.audit(id, body.get("requestNo"));
        return success();
    }

    @PreAuthorize("@ss.hasPermi('biz:stockOut:confirm')")
    @PostMapping("/{id}/complete")
    public AjaxResult complete(@PathVariable Long id, @RequestBody(required = false) Map<String, String> body)
    {
        salesOrderService.complete(id, body == null ? null : body.get("remark"));
        return success();
    }
}
