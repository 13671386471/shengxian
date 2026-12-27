package com.ruoyi.biz.controller.pc;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.biz.domain.bo.ArrivalSubmitDTO;
import com.ruoyi.biz.domain.entity.BizArrivalRecord;
import com.ruoyi.biz.service.ArrivalService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 到货登记 /api/pc/arrival（阶段 2 / WBS B5）
 * 刻意不提供 PUT / DELETE：提交生成入库单后不可修改删除（F-06），异常处理走报损单。
 */
@RestController
@RequestMapping("/api/pc/arrival")
public class BizArrivalController extends BaseController
{
    @Autowired private ArrivalService arrivalService;

    @PreAuthorize("@ss.hasPermi('biz:arrival:add')")
    @PostMapping
    public AjaxResult submit(@RequestBody ArrivalSubmitDTO dto)
    {
        return success(arrivalService.submit(dto));
    }

    @PreAuthorize("@ss.hasPermi('biz:arrival:list')")
    @GetMapping
    public TableDataInfo list(BizArrivalRecord query)
    {
        startPage();
        List<BizArrivalRecord> list = arrivalService.selectList(query);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('biz:arrival:list')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id)
    {
        return success(arrivalService.selectById(id));
    }
}
