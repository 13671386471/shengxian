package com.ruoyi.biz.controller.pc;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.biz.domain.bo.TransferCmd;
import com.ruoyi.biz.domain.entity.BizTransfer;
import com.ruoyi.biz.service.TransferService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
/** 内部调拨 /api/pc/transfer（阶段 4 / WBS B7） */
@RestController
@RequestMapping("/api/pc/transfer")
public class BizTransferController extends BaseController {
    @Autowired private TransferService transferService;
    @PreAuthorize("@ss.hasPermi('biz:transfer:add')")
    @PostMapping
    public AjaxResult add(@RequestBody TransferCmd cmd) { return success(transferService.submit(cmd)); }
    @PreAuthorize("@ss.hasPermi('biz:transfer:list')")
    @GetMapping
    public TableDataInfo list(BizTransfer query) { startPage(); List<BizTransfer> list=transferService.selectList(query); return getDataTable(list); }
}
