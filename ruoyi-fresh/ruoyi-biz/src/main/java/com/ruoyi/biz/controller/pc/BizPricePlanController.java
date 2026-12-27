package com.ruoyi.biz.controller.pc;

import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.biz.domain.bo.PricePlanSaveCmd;
import com.ruoyi.biz.domain.entity.BizPricePlan;
import com.ruoyi.biz.service.PricePlanService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;

/** 报价方案与报价匹配 /api/pc/pricePlan、/api/pc/price */
@RestController
@RequestMapping("/api/pc")
public class BizPricePlanController extends BaseController
{
    @Autowired
    private PricePlanService pricePlanService;

    @PreAuthorize("@ss.hasPermi('biz:pricePlan:list')")
    @GetMapping("/pricePlan")
    public TableDataInfo list(BizPricePlan query)
    {
        startPage();
        List<BizPricePlan> list = pricePlanService.selectList(query);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('biz:pricePlan:list')")
    @GetMapping("/pricePlan/{id}")
    public AjaxResult getInfo(@PathVariable Long id)
    {
        return success(pricePlanService.selectById(id));
    }

    @PreAuthorize("@ss.hasPermi('biz:pricePlan:list')")
    @PostMapping("/pricePlan")
    public AjaxResult add(@RequestBody PricePlanSaveCmd entity)
    {
        return toAjax(pricePlanService.insert(entity));
    }

    @PreAuthorize("@ss.hasPermi('biz:pricePlan:list')")
    @PutMapping("/pricePlan")
    public AjaxResult edit(@RequestBody PricePlanSaveCmd entity)
    {
        return toAjax(pricePlanService.update(entity));
    }

    @PreAuthorize("@ss.hasPermi('biz:pricePlan:list')")
    @DeleteMapping("/pricePlan/{id}")
    public AjaxResult remove(@PathVariable Long id)
    {
        return toAjax(pricePlanService.deleteById(id));
    }

    @PreAuthorize("@ss.hasPermi('biz:sales:order:add') or @ss.hasPermi('biz:pricePlan:list')")
    @GetMapping("/price/match")
    public AjaxResult match(@RequestParam Long customerId, @RequestParam Long productId)
    {
        Map<String, Object> matched = pricePlanService.matchPrice(customerId, productId);
        return success(matched);
    }
}
