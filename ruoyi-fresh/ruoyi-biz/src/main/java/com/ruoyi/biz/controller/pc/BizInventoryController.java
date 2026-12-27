package com.ruoyi.biz.controller.pc;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.biz.annotation.Idempotent;
import com.ruoyi.biz.constant.BizErrorCode;
import com.ruoyi.biz.domain.bo.BizInventoryChangeCmd;
import com.ruoyi.biz.domain.bo.InventoryInitCmd;
import com.ruoyi.biz.domain.entity.BizInventory;
import com.ruoyi.biz.enums.InventoryBizType;
import com.ruoyi.biz.domain.entity.BizInventoryFlow;
import com.ruoyi.biz.service.InventoryQueryService;
import com.ruoyi.biz.service.InventoryService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.exception.ServiceException;
/** 实时库存与流水 /api/pc/inventory（阶段 4 / WBS B4 补全） */
@RestController
@RequestMapping("/api/pc/inventory")
public class BizInventoryController extends BaseController {
    @Autowired private InventoryQueryService inventoryQueryService;
    @Autowired private InventoryService inventoryService;
    @PreAuthorize("@ss.hasPermi('biz:inventory:list')")
    @GetMapping
    public TableDataInfo list(@RequestParam(required=false) Long productId, @RequestParam(required=false) Long areaId) {
        startPage();
        List<BizInventory> list = inventoryQueryService.selectInventory(productId, areaId);
        return getDataTable(list);
    }
    /** 期初库存：只经库存唯一入口写 INIT 流水，禁止直接 INSERT biz_inventory（设计文档 9.3） */
    @PreAuthorize("@ss.hasPermi('biz:inventory:init')")
    @Idempotent(bizType="INIT")
    @PostMapping("/init")
    public AjaxResult init(@RequestBody InventoryInitCmd cmd) {
        if (cmd.getProductId()==null || cmd.getAreaId()==null || cmd.getQty()==null
            || cmd.getQty().compareTo(BigDecimal.ZERO)<=0) {
            throw new ServiceException("商品、库区与期初数量不能为空且须大于0", BizErrorCode.PARAM_INVALID);
        }
        BizInventoryChangeCmd change=new BizInventoryChangeCmd();
        change.setBizType(InventoryBizType.INIT.code());
        change.setBizNo("INIT");
        change.setProductId(cmd.getProductId()); change.setAreaId(cmd.getAreaId());
        change.setQtyDelta(cmd.getQty());
        change.setUnitCost(cmd.getUnitCost()==null?BigDecimal.ZERO:cmd.getUnitCost());
        inventoryService.change(change);
        return success();
    }
    @PreAuthorize("@ss.hasPermi('biz:flow:list')")
    @GetMapping("/flow")
    public TableDataInfo flow(@RequestParam(required=false) String bizNo,
        @RequestParam(required=false) Long productId, @RequestParam(required=false) Long areaId,
        @RequestParam(required=false) String bizType,
        @RequestParam(required=false) String beginTime, @RequestParam(required=false) String endTime) {
        startPage();
        List<BizInventoryFlow> list = inventoryQueryService.selectFlow(bizNo, productId, areaId, bizType, beginTime, endTime);
        return getDataTable(list);
    }
}
