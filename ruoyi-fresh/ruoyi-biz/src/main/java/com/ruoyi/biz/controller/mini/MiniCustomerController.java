package com.ruoyi.biz.controller.mini;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import com.ruoyi.biz.constant.BizConstants;
import com.ruoyi.biz.context.BizCustomerContext;
import com.ruoyi.biz.domain.bo.SalesOrderSaveCmd;
import com.ruoyi.biz.domain.entity.BizProduct;
import com.ruoyi.biz.domain.entity.BizSalesOrder;
import com.ruoyi.biz.domain.entity.BizStatement;
import com.ruoyi.biz.enums.SalesOrderStatus;
import com.ruoyi.biz.service.MiniAuthService;
import com.ruoyi.biz.service.PricePlanService;
import com.ruoyi.biz.service.ProductService;
import com.ruoyi.biz.service.SalesOrderService;
import com.ruoyi.biz.service.StatementService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.biz.constant.BizErrorCode;

/**
 * 小程序客户端接口：仅 customer token 可访问，强制 customerId 上下文（F-08、P-03）
 */
@RestController
@RequestMapping("/api/mini/customer")
public class MiniCustomerController extends BaseController
{
    @Autowired
    private ProductService productService;

    @Autowired
    private PricePlanService pricePlanService;

    @Autowired
    private MiniAuthService miniAuthService;

    @Autowired
    private SalesOrderService salesOrderService;

    @Autowired
    private StatementService statementService;

    @GetMapping("/health")
    public AjaxResult health()
    {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("customerId", BizCustomerContext.getCustomerId());
        data.put("apiGroup", "/api/mini/customer/**");
        return AjaxResult.success(data);
    }

    /** 绑定码 + 预留手机号校验，签发 customer token（凭服务端 preToken，防伪造 openid） */
    @PostMapping("/bind")
    public AjaxResult bind(@RequestBody Map<String, String> body)
    {
        return success(miniAuthService.bind(body.get("preToken"), body.get("bindCode"), body.get("phone")));
    }

    /** 商品与专属报价：必须登录后按客户报价返回，未登录无法访问 */
    @GetMapping("/goods")
    public AjaxResult goods(@RequestParam(required = false) String category,
                            @RequestParam(required = false) String keyword)
    {
        Long customerId = BizCustomerContext.getCustomerId();
        BizProduct query = new BizProduct();
        query.setStatus(BizConstants.STATUS_NORMAL);
        if (StringUtils.isNotEmpty(category))
        {
            query.setCategory(category);
        }
        if (StringUtils.isNotEmpty(keyword))
        {
            query.setName(keyword);
        }
        List<Map<String, Object>> result = new ArrayList<>();
        for (BizProduct product : productService.selectList(query))
        {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", product.getId());
            item.put("name", product.getName());
            item.put("category", product.getCategory());
            item.put("spec", product.getSpec());
            item.put("baseUnit", product.getBaseUnit());
            item.put("auxUnit", product.getAuxUnit());
            item.put("convertRate", product.getConvertRate());
            item.put("barcode", product.getBarcode());
            item.put("imageUrl", product.getImageUrl());
            try
            {
                Map<String, Object> matched = pricePlanService.matchPrice(customerId, product.getId());
                item.put("salePrice", matched.get("sale_price"));
                item.put("priceTargetType", matched.get("target_type"));
            }
            catch (com.ruoyi.common.exception.ServiceException e)
            {
                item.put("salePrice", null);
                item.put("priceTargetType", "NONE");
            }
            result.add(item);
        }
        return success(result);
    }

    /** 小程序提交订单：customerId / source 由服务端强制覆盖（F-08、P-03） */
    @PostMapping("/order")
    public AjaxResult submitOrder(@RequestBody SalesOrderSaveCmd cmd)
    {
        Long customerId = BizCustomerContext.getCustomerId();
        if (customerId == null) { throw new ServiceException("客户身份无效", BizErrorCode.ACCESS_DENIED); }
        cmd.setCustomerId(customerId);
        cmd.setSource("MINI");
        return success(salesOrderService.create(cmd, "MINI"));
    }

    /** 我的订单：强制 customer_id 过滤 */
    @GetMapping("/order")
    public AjaxResult myOrders()
    {
        BizSalesOrder query = new BizSalesOrder();
        query.setCustomerId(BizCustomerContext.getCustomerId());
        return success(salesOrderService.selectList(query));
    }

    @GetMapping("/order/{id}")
    public AjaxResult myOrderDetail(@PathVariable Long id)
    {
        BizSalesOrder order = salesOrderService.selectById(id);
        if (order == null || !BizCustomerContext.getCustomerId().equals(order.getCustomerId()))
        {
            throw new ServiceException("无权查看该订单", BizErrorCode.ACCESS_DENIED);
        }
        return success(order);
    }

    /** 我的欠款与对账概览（F-14 派生口径：欠款 = 应收 − 累计收款） */
    @GetMapping("/debt")
    public AjaxResult myDebt()
    {
        BizSalesOrder query = new BizSalesOrder();
        query.setCustomerId(BizCustomerContext.getCustomerId());
        BigDecimal totalReceivable = BigDecimal.ZERO;
        BigDecimal totalPaid = BigDecimal.ZERO;
        List<BizSalesOrder> orders = new ArrayList<>();
        for (BizSalesOrder o : salesOrderService.selectList(query))
        {
            if (!SalesOrderStatus.DELIVERED.contains(o.getStatus())) { continue; }
            totalReceivable = totalReceivable.add(nz(o.getReceivableAmount()));
            totalPaid = totalPaid.add(nz(o.getPaidAmount()));
            orders.add(o);
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("totalReceivable", totalReceivable);
        data.put("totalPaid", totalPaid);
        data.put("totalUnpaid", totalReceivable.subtract(totalPaid));
        data.put("orders", orders);
        return success(data);
    }

    /** 我的对账单（按账期倒序，强制 customer_id 过滤） */
    @GetMapping("/statement")
    public AjaxResult myStatements(@RequestParam(required = false) String period)
    {
        BizStatement query = new BizStatement();
        query.setCustomerId(BizCustomerContext.getCustomerId());
        if (StringUtils.isNotEmpty(period)) { query.setPeriod(period); }
        return success(statementService.selectList(query));
    }

    /** 对账单明细（含订单维度明细与 D-03 恒等式数据） */
    @GetMapping("/statement/{id}")
    public AjaxResult myStatementDetail(@PathVariable Long id)
    {
        BizStatement st = statementService.selectById(id);
        if (st == null || !BizCustomerContext.getCustomerId().equals(st.getCustomerId()))
        {
            throw new ServiceException("无权查看该对账单", BizErrorCode.ACCESS_DENIED);
        }
        return success(st);
    }

    private BigDecimal nz(BigDecimal v) { return v == null ? BigDecimal.ZERO : v; }
}
