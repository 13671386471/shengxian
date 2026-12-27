package com.ruoyi.biz.controller.pc;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.biz.domain.bo.PurchaseCloseCmd;
import com.ruoyi.biz.domain.bo.PurchaseOrderSaveCmd;
import com.ruoyi.biz.domain.entity.BizArrivalRecord;
import com.ruoyi.biz.domain.entity.BizPurchaseOrder;
import com.ruoyi.biz.service.ArrivalService;
import com.ruoyi.biz.service.PurchaseService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;

/** 采购单管理 /api/pc/purchase（阶段 2 / WBS B5） */
@RestController
@RequestMapping("/api/pc/purchase")
public class BizPurchaseController extends BaseController
{
    @Autowired private PurchaseService purchaseService;
    @Autowired private ArrivalService arrivalService;

    @PreAuthorize("@ss.hasPermi('biz:purchase:list')")
    @GetMapping
    public TableDataInfo list(BizPurchaseOrder query)
    {
        startPage();
        return getDataTable(purchaseService.selectList(query));
    }

    @PreAuthorize("@ss.hasPermi('biz:purchase:list')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id)
    {
        BizPurchaseOrder order = purchaseService.selectById(id);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("order", order);
        data.put("items", purchaseService.selectItems(id));
        return success(data);
    }

    @PreAuthorize("@ss.hasPermi('biz:purchase:list')")
    @GetMapping("/{id}/items")
    public AjaxResult items(@PathVariable Long id)
    {
        return success(purchaseService.selectItems(id));
    }

    /** 分批到货记录列表（F-04） */
    @PreAuthorize("@ss.hasPermi('biz:purchase:list')")
    @GetMapping("/{id}/arrivals")
    public AjaxResult arrivals(@PathVariable Long id)
    {
        List<BizArrivalRecord> list = arrivalService.selectByPurchaseId(id);
        return success(list);
    }

    @PreAuthorize("@ss.hasPermi('biz:purchase:list')")
    @PostMapping
    public AjaxResult add(@RequestBody PurchaseOrderSaveCmd cmd)
    {
        return success(purchaseService.save(cmd));
    }

    /** 仅 WAIT_ARRIVAL 可改，状态校验在 Service */
    @PreAuthorize("@ss.hasPermi('biz:purchase:list')")
    @PutMapping
    public AjaxResult edit(@RequestBody PurchaseOrderSaveCmd cmd)
    {
        return success(purchaseService.save(cmd));
    }

    /** 未到齐人工关闭，必填关闭原因（F-07），Service 上带 PURCHASE_CLOSE 幂等 */
    @PreAuthorize("@ss.hasPermi('biz:purchase:close')")
    @PostMapping("/{id}/close")
    public AjaxResult close(@PathVariable Long id, @RequestBody PurchaseCloseCmd cmd)
    {
        purchaseService.close(id, cmd);
        return success();
    }

    @PreAuthorize("@ss.hasPermi('biz:purchase:list')")
    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id)
    {
        return toAjax(purchaseService.deleteById(id));
    }
}
