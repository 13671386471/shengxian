package com.ruoyi.biz.controller.pc;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.biz.service.ExportService;
import com.ruoyi.common.core.controller.BaseController;
import jakarta.servlet.http.HttpServletResponse;
/** Excel 导出 /api/pc/export/{type}（阶段 5 / S-02） */
@RestController
@RequestMapping("/api/pc/export")
public class BizExportController extends BaseController {
    @Autowired private ExportService exportService;
    @PreAuthorize("@ss.hasPermi('biz:report:export')")
    @GetMapping("/{type}")
    public void export(@PathVariable String type,String beginTime,String endTime,HttpServletResponse response)
        throws java.io.IOException { exportService.export(type,beginTime,endTime,response); }
}
