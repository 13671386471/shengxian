package com.ruoyi.biz.controller.mini;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.biz.domain.bo.ArrivalSubmitDTO;
import com.ruoyi.biz.domain.bo.DeliverConfirmCmd;
import com.ruoyi.biz.domain.bo.SortSubmitCmd;
import com.ruoyi.biz.domain.bo.CheckScanSubmitCmd;
import com.ruoyi.biz.domain.bo.StockCheckCreateCmd;
import com.ruoyi.biz.domain.entity.BizArrivalRecord;
import com.ruoyi.biz.domain.entity.BizPurchaseItem;
import com.ruoyi.biz.domain.entity.BizPurchaseOrder;
import com.ruoyi.biz.domain.entity.BizProduct;
import com.ruoyi.biz.domain.entity.BizSalesOrder;
import com.ruoyi.biz.domain.entity.BizStockCheck;
import com.ruoyi.biz.domain.entity.BizSortTask;
import com.ruoyi.biz.domain.entity.BizStockOut;
import com.ruoyi.biz.domain.entity.BizWarehouseArea;
import com.ruoyi.biz.mapper.BizWarehouseAreaMapper;
import com.ruoyi.biz.service.ArrivalService;
import com.ruoyi.biz.service.PurchaseService;
import com.ruoyi.biz.service.SalesOrderService;
import com.ruoyi.biz.service.SortTaskService;
import com.ruoyi.biz.service.StockOutService;
import com.ruoyi.biz.service.StockCheckService;
import com.ruoyi.biz.mapper.BizProductMapper;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.biz.constant.BizErrorCode;

/**
 * 小程序员工端（阶段 2 / WBS MI2）
 * 仅 staff token（RuoYi TokenService 构造 LoginUser）可访问；客户 token 由 MiniTokenFilter 直接 403。
 */
@RestController
@RequestMapping("/api/mini/staff")
public class MiniStaffController
{
    @Autowired private PurchaseService purchaseService;
    @Autowired private ArrivalService arrivalService;
    @Autowired private BizWarehouseAreaMapper areaMapper;
    @Autowired private SalesOrderService salesOrderService;
    @Autowired private SortTaskService sortTaskService;
    @Autowired private StockOutService stockOutService;
    @Autowired private StockCheckService stockCheckService;
    @Autowired private BizProductMapper productMapper;

    @GetMapping("/health")
    public AjaxResult health()
    {
        LoginUser user = SecurityUtils.getLoginUser();
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("userId", user.getUserId());
        data.put("username", user.getUsername());
        data.put("apiGroup", "/api/mini/staff/**");
        return AjaxResult.success(data);
    }

    /** 待到货采购单 + 各单明细（简化到货登记的数据源） */
    @GetMapping("/arrivalTasks")
    public AjaxResult arrivalTasks()
    {
        List<BizPurchaseOrder> orders = purchaseService.selectWaitArrival();
        List<Map<String, Object>> data = new ArrayList<>();
        for (BizPurchaseOrder order : orders)
        {
            List<BizPurchaseItem> items = purchaseService.selectItems(order.getId());
            boolean hasRemain = false;
            for (BizPurchaseItem item : items)
            {
                if (item.getRemainBaseQty() != null && item.getRemainBaseQty().signum() > 0)
                {
                    hasRemain = true;
                }
            }
            if (hasRemain)
            {
                Map<String, Object> one = new LinkedHashMap<>();
                one.put("order", order);
                one.put("items", items);
                data.add(one);
            }
        }
        return AjaxResult.success(data);
    }

    /** 到货登记可选库区（正常状态） */
    @GetMapping("/areas")
    public AjaxResult areas()
    {
        BizWarehouseArea query = new BizWarehouseArea();
        query.setStatus("0");
        return AjaxResult.success(areaMapper.selectList(query));
    }

    /** 简化到货登记：复用 ArrivalService.submit（幂等、超收、库存变动口径与 PC 完全一致） */
    @PostMapping("/arrival")
    public AjaxResult arrival(@RequestBody ArrivalSubmitDTO dto)
    {
        BizArrivalRecord record = arrivalService.submit(dto);
        return AjaxResult.success(record);
    }

    /** 我的分拣任务（员工 token 的 LoginUser 决定身份，客户端不可伪造） */
    @GetMapping("/sortTasks")
    public AjaxResult sortTasks()
    {
        LoginUser user = SecurityUtils.getLoginUser();
        List<BizSortTask> tasks = sortTaskService.selectByUser(user.getUserId());
        List<Map<String, Object>> data = new ArrayList<>();
        for (BizSortTask t : tasks)
        {
            Map<String, Object> one = new LinkedHashMap<>();
            one.put("task", t);
            one.put("items", sortTaskService.selectItems(t.getId()));
            data.add(one);
        }
        return AjaxResult.success(data);
    }

    /** 分拣实出录入：复用 SortTaskService.submit（幂等口径与 PC 一致） */
    @PostMapping("/sort/{id}/submit")
    public AjaxResult submitSort(@PathVariable("id") Long id, @RequestBody SortSubmitCmd cmd)
    {
        sortTaskService.submit(id, cmd);
        return AjaxResult.success();
    }

    /** 待配送任务 */
    @GetMapping("/deliverTasks")
    public AjaxResult deliverTasks()
    {
        LoginUser user = SecurityUtils.getLoginUser();
        List<BizSalesOrder> orders = salesOrderService.selectDeliverTasks(user.getUserId());
        List<Map<String, Object>> data = new ArrayList<>();
        for (BizSalesOrder o : orders)
        {
            Map<String, Object> one = new LinkedHashMap<>();
            one.put("order", o);
            one.put("items", salesOrderService.selectItems(o.getId()));
            data.add(one);
        }
        return AjaxResult.success(data);
    }

    /** 发货确认：复用 StockOutService.confirm（幂等 DELIVER） */
    @PostMapping("/deliver/confirm")
    public AjaxResult confirmDeliver(@RequestBody DeliverConfirmCmd cmd)
    {
        BizStockOut out = stockOutService.confirm(cmd);
        return AjaxResult.success(out);
    }

    /** 配送备注 */
    @PostMapping("/deliver/remark")
    public AjaxResult deliverRemark(@RequestBody Map<String, Object> body)
    {
        Long id = body.get("salesId") == null ? null : Long.valueOf(body.get("salesId").toString());
        if (id == null) { throw new ServiceException("订单ID不能为空", BizErrorCode.PARAM_INVALID); }
        salesOrderService.remark(id, body.get("remark") == null ? "" : body.get("remark").toString());
        return AjaxResult.success();
    }

    /** 确认送达 */
    @PostMapping("/deliver/complete")
    public AjaxResult deliverComplete(@RequestBody Map<String, Object> body)
    {
        Long id = body.get("salesId") == null ? null : Long.valueOf(body.get("salesId").toString());
        if (id == null) { throw new ServiceException("订单ID不能为空", BizErrorCode.PARAM_INVALID); }
        salesOrderService.complete(id, body.get("remark") == null ? null : body.get("remark").toString());
        return AjaxResult.success();
    }

    /** 待盘任务（小程序扫码盘点入口） */
    @GetMapping("/checkTasks")
    public AjaxResult checkTasks() { return AjaxResult.success(stockCheckService.selectChecking()); }

    /** 扫码盘点：创建任务（复用 PC 的账面快照与库区冻结逻辑） */
    @PostMapping("/check/create")
    public AjaxResult createCheck(@RequestBody StockCheckCreateCmd cmd)
    {
        return AjaxResult.success(stockCheckService.create(cmd));
    }

    /** 条码精确 + 名称/拼音码模糊检索（扫码无结果时兜底） */
    @GetMapping("/check/product")
    public AjaxResult checkProduct(@RequestParam String keyword)
    {
        return AjaxResult.success(productMapper.selectByKeyword(keyword));
    }

    /** 待盘明细（含账面数，明盘） */
    @GetMapping("/check/{id}/items")
    public AjaxResult checkItems(@PathVariable("id") Long id)
    {
        return AjaxResult.success(stockCheckService.selectItems(id));
    }

    /** 批量提交扫码实盘数（幂等 SCAN_CHECK，弱网重试沿用原 requestNo） */
    @PostMapping("/check/submit")
    public AjaxResult submitCheck(@RequestBody CheckScanSubmitCmd cmd)
    {
        return AjaxResult.success(stockCheckService.submitScan(cmd));
    }
}
