package com.ruoyi.biz.controller.pc;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.biz.domain.bo.PaymentReceiveCmd;
import com.ruoyi.biz.domain.entity.BizPaymentRecord;
import com.ruoyi.biz.service.PaymentService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;

/** 收款登记 /api/pc/payment（阶段 3 / WBS B6） */
@RestController
@RequestMapping("/api/pc/payment")
public class BizPaymentController extends BaseController
{
    @Autowired private PaymentService paymentService;

    @PreAuthorize("@ss.hasPermi('biz:payment:add')")
    @PostMapping
    public AjaxResult add(@RequestBody PaymentReceiveCmd cmd)
    {
        return success(paymentService.receive(cmd));
    }

    @PreAuthorize("@ss.hasPermi('biz:payment:list')")
    @GetMapping
    public TableDataInfo list(BizPaymentRecord query)
    {
        startPage();
        List<BizPaymentRecord> list = paymentService.selectList(query);
        return getDataTable(list);
    }
}
