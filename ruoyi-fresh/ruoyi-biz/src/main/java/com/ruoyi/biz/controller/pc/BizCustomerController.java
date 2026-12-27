package com.ruoyi.biz.controller.pc;

import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.biz.domain.entity.BizCustomer;
import com.ruoyi.biz.service.CustomerService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;

/** 客户档案与绑定码 /api/pc/customer */
@RestController
@RequestMapping("/api/pc/customer")
public class BizCustomerController extends BaseController
{
    @Autowired
    private CustomerService customerService;

    @PreAuthorize("@ss.hasPermi('biz:customer:list')")
    @GetMapping
    public TableDataInfo list(BizCustomer query)
    {
        startPage();
        List<BizCustomer> list = customerService.selectList(query);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('biz:customer:list')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id)
    {
        return success(customerService.selectById(id));
    }

    @PreAuthorize("@ss.hasPermi('biz:customer:list')")
    @PostMapping
    public AjaxResult add(@RequestBody BizCustomer entity)
    {
        return toAjax(customerService.insert(entity));
    }

    @PreAuthorize("@ss.hasPermi('biz:customer:list')")
    @PutMapping
    public AjaxResult edit(@RequestBody BizCustomer entity)
    {
        return toAjax(customerService.update(entity));
    }

    @PreAuthorize("@ss.hasPermi('biz:customer:list')")
    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id)
    {
        return toAjax(customerService.deleteById(id));
    }

    @PreAuthorize("@ss.hasPermi('biz:customer:bind')")
    @GetMapping("/bindCode/{id}")
    public AjaxResult bindCode(@PathVariable Long id)
    {
        Map<String, Object> data = customerService.generateBindCode(id);
        return success(data);
    }
}
