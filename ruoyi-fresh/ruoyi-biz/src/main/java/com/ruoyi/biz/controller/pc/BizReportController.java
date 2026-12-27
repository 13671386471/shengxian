package com.ruoyi.biz.controller.pc;
import java.util.List; import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.biz.service.ReportService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
/** 多维汇总报表 /api/pc/report（阶段 5 / WBS B8 / F-19~F-21） */
@RestController
@RequestMapping("/api/pc/report")
public class BizReportController extends BaseController {
    @Autowired private ReportService reportService;
    @PreAuthorize("@ss.hasPermi('biz:report:purchase')")
    @GetMapping("/purchase")
    public AjaxResult purchase(String dim,String beginTime,String endTime,Long supplierId,String category) {
        return success(reportService.purchase(dim,beginTime,endTime,supplierId,category));
    }
    @PreAuthorize("@ss.hasPermi('biz:report:sales')")
    @GetMapping("/sales")
    public AjaxResult sales(String dim,String beginTime,String endTime,Long customerId,String category,Long salesmanId) {
        return success(reportService.sales(dim,beginTime,endTime,customerId,category,salesmanId));
    }
    @PreAuthorize("@ss.hasPermi('biz:report:loss')")
    @GetMapping("/loss")
    public AjaxResult loss(String dim,String beginTime,String endTime,String lossStage) {
        return success(reportService.loss(dim,beginTime,endTime,lossStage));
    }
    @PreAuthorize("@ss.hasPermi('biz:report:debt')")
    @GetMapping("/debt")
    public AjaxResult debt(Long customerId,Long salesmanId) {
        return success(reportService.debt(customerId,salesmanId));
    }
}
