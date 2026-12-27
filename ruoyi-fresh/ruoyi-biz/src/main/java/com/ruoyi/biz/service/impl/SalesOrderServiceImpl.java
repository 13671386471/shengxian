package com.ruoyi.biz.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.biz.annotation.Idempotent;
import com.ruoyi.biz.constant.BillPrefix;
import com.ruoyi.biz.constant.BizConstants;
import com.ruoyi.biz.constant.BizErrorCode;
import com.ruoyi.biz.domain.bo.BizInventoryChangeCmd;
import com.ruoyi.biz.domain.bo.SalesItemCmd;
import com.ruoyi.biz.domain.bo.SalesOrderCancelCmd;
import com.ruoyi.biz.domain.bo.SalesOrderSaveCmd;
import com.ruoyi.biz.domain.bo.SalesPriceChangeCmd;
import com.ruoyi.biz.domain.entity.BizCustomer;
import com.ruoyi.biz.domain.entity.BizIdempotent;
import com.ruoyi.biz.domain.entity.BizOperationLog;
import com.ruoyi.biz.domain.entity.BizProduct;
import com.ruoyi.biz.domain.entity.BizSalesItem;
import com.ruoyi.biz.domain.entity.BizSalesOrder;
import com.ruoyi.biz.enums.InventoryBizType;
import com.ruoyi.biz.enums.SalesOrderStatus;
import com.ruoyi.biz.enums.SettlementStatus;
import com.ruoyi.biz.mapper.BizCustomerMapper;
import com.ruoyi.biz.mapper.BizIdempotentMapper;
import com.ruoyi.biz.mapper.BizOperationLogMapper;
import com.ruoyi.biz.mapper.BizProductMapper;
import com.ruoyi.biz.mapper.BizSalesItemMapper;
import com.ruoyi.biz.mapper.BizSalesOrderMapper;
import com.ruoyi.biz.service.BaseBizService;
import com.ruoyi.biz.service.InventoryService;
import com.ruoyi.biz.service.PricePlanService;
import com.ruoyi.biz.service.SalesOrderService;
import com.ruoyi.biz.util.BillNoUtil;
import com.ruoyi.biz.util.UnitConvertUtil;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.service.ISysConfigService;

/**
 * 销售订单（设计文档 5.2 / 6.6 / 6.7，阶段 3 / WBS B6）
 * 业务口径：应收=实出数量×单价（发货时重算），实收/欠款一律由收款记录派生。
 */
@Service
public class SalesOrderServiceImpl extends BaseBizService implements SalesOrderService
{
    @Autowired private BizSalesOrderMapper orderMapper;
    @Autowired private BizSalesItemMapper itemMapper;
    @Autowired private BizProductMapper productMapper;
    @Autowired private BizCustomerMapper customerMapper;
    @Autowired private BizIdempotentMapper idempotentMapper;
    @Autowired private BizOperationLogMapper logMapper;
    @Autowired private BillNoUtil billNoUtil;
    @Autowired private PricePlanService pricePlanService;
    @Autowired private InventoryService inventoryService;
    @Autowired private ISysConfigService configService;

    @Override
    public List<BizSalesOrder> selectList(BizSalesOrder query)
    {
        if (query == null) { query = new BizSalesOrder(); }
        if (isSalesmanOnly()) { query.setSalesmanId(currentUserId()); }
        return orderMapper.selectList(query);
    }

    @Override
    public BizSalesOrder selectById(Long id)
    {
        BizSalesOrder order = orderMapper.selectById(id);
        if (order == null) { return null; }
        if (isSalesmanOnly() && !eq(order.getSalesmanId(), currentUserId()))
        {
            throw new ServiceException("无权查看其它业务员的订单", BizErrorCode.ACCESS_DENIED);
        }
        order.setItems(itemMapper.selectBySalesId(id));
        return order;
    }

    @Override
    public List<BizSalesItem> selectItems(Long salesId)
    {
        return itemMapper.selectBySalesId(salesId);
    }

    @Override
    public List<BizSalesOrder> selectDeliverTasks(Long deliveryUserId)
    {
        return orderMapper.selectWaitDelivery(deliveryUserId);
    }

    private boolean needAudit()
    {
        String value = configService.selectConfigByKey(BizConstants.KEY_ORDER_NEED_AUDIT);
        return "Y".equalsIgnoreCase(value);
    }

    @Override
    @Idempotent(bizType = "SALES_ORDER")
    @Transactional(rollbackFor = Exception.class)
    public Long create(SalesOrderSaveCmd cmd, String source)
    {
        if (cmd == null || cmd.getCustomerId() == null || cmd.getItems() == null || cmd.getItems().isEmpty())
        {
            throw new ServiceException("客户与订单明细不能为空", BizErrorCode.PARAM_INVALID);
        }
        BizCustomer customer = customerMapper.selectById(cmd.getCustomerId());
        if (customer == null || !BizConstants.STATUS_NORMAL.equals(customer.getStatus()))
        {
            throw new ServiceException("客户不存在或已停用", BizErrorCode.PARAM_INVALID);
        }
        if (isSalesmanOnly() && !eq(customer.getSalesmanId(), currentUserId()))
        {
            throw new ServiceException("业务员只能为本人客户开单", BizErrorCode.ACCESS_DENIED);
        }
        String orderNo = billNoUtil.next(BillPrefix.XS);
        String username = currentUsername();
        Date orderDate = parseDate(cmd.getOrderDate(), new Date());

        BizSalesOrder order = new BizSalesOrder();
        order.setOrderNo(orderNo);
        order.setCustomerId(customer.getId());
        order.setSalesmanId(isSalesmanOnly() ? currentUserId() : customer.getSalesmanId());
        order.setSource(source);       // 服务端强制覆盖，不接受客户端伪造
        order.setOrderDate(orderDate);
        order.setDeliveryDate(parseDate(cmd.getDeliveryDate(), null));
        order.setDeliveryUserId(cmd.getDeliveryUserId());
        order.setStatus(needAudit() ? SalesOrderStatus.WAIT_AUDIT.name() : SalesOrderStatus.WAIT_SORT.name());
        order.setDiscountAmount(nz(cmd.getDiscountAmount()).setScale(2, RoundingMode.HALF_UP));
        order.setSettlementStatus(SettlementStatus.UNPAID.name());
        order.setReceivableAmount(BigDecimal.ZERO.setScale(2)); // NOT NULL 占位，明细写入后按实出/预估重算
        order.setRemark(cmd.getRemark());
        order.setCreateBy(username);
        order.setUpdateBy(username);
        orderMapper.insert(order);

        List<BizSalesItem> items = buildItems(order.getId(), customer.getId(), cmd.getItems(), username, orderNo);
        itemMapper.insertBatch(items);
        BigDecimal total = BigDecimal.ZERO;
        for (BizSalesItem it : items) { total = total.add(nz(it.getLineAmount())); }
        order.setReceivableAmount(nonNegative(total.subtract(nz(order.getDiscountAmount()))));
        orderMapper.updateStatus(order);

        idempotentMapper.updateBizNo(cmd.getRequestNo(), orderNo);
        writeLog(orderNo, "CREATE", "来源 " + source + "，客户 " + customer.getId()
            + "，明细 " + items.size() + " 行，预估应收 " + order.getReceivableAmount()
            + (needAudit() ? "，需审核" : ""));
        return order.getId();
    }

    /** 构造明细：单价未显式给出时按报价三级匹配自动带出，改价写业务日志留痕 */
    private List<BizSalesItem> buildItems(Long salesId, Long customerId, List<SalesItemCmd> cmds, String username, String orderNo)
    {
        Set<Long> productIds = new HashSet<>();
        List<BizSalesItem> result = new ArrayList<>();
        List<String> priceChanges = new ArrayList<>();
        for (SalesItemCmd c : cmds)
        {
            if (c == null || c.getProductId() == null || !productIds.add(c.getProductId()))
            {
                throw new ServiceException("订单明细商品重复或为空", BizErrorCode.PARAM_INVALID);
            }
            if (c.getOrderQty() == null || c.getOrderQty().signum() <= 0)
            {
                throw new ServiceException("下单数量须大于 0", BizErrorCode.PARAM_INVALID);
            }
            BizProduct product = productMapper.selectById(c.getProductId());
            if (product == null || !BizConstants.STATUS_NORMAL.equals(product.getStatus()))
            {
                throw new ServiceException("商品不存在或已停用：" + c.getProductId(), BizErrorCode.PARAM_INVALID);
            }
            BigDecimal rate = c.getConvertRate() == null || c.getConvertRate().signum() <= 0
                ? nz(product.getConvertRate()).signum() > 0 ? nz(product.getConvertRate()) : BigDecimal.ONE
                : c.getConvertRate();
            String unit = StringUtils.isEmpty(c.getUnit())
                ? (StringUtils.isEmpty(product.getAuxUnit()) ? product.getBaseUnit() : product.getAuxUnit())
                : c.getUnit();
            BigDecimal autoPrice = null;
            try
            {
                Map<String, Object> matched = pricePlanService.matchPrice(customerId, product.getId());
                Object v = matched.get("sale_price");
                if (v instanceof BigDecimal) { autoPrice = (BigDecimal) v; }
                else if (v != null) { autoPrice = new BigDecimal(v.toString()); }
            }
            catch (ServiceException ignored) { autoPrice = null; }
            BigDecimal price = c.getSalePrice() == null ? autoPrice : c.getSalePrice();
            if (price == null || price.signum() < 0)
            {
                throw new ServiceException("商品未配置有效报价且未指定单价：" + product.getName(),
                    BizErrorCode.PRICE_NOT_FOUND);
            }
            price = price.setScale(2, RoundingMode.HALF_UP);
            if (autoPrice != null && c.getSalePrice() != null
                && autoPrice.setScale(2, RoundingMode.HALF_UP).compareTo(price) != 0)
            {
                priceChanges.add(product.getName() + " " + autoPrice.setScale(2, RoundingMode.HALF_UP)
                    + " -> " + price);
            }
            BigDecimal orderQty = c.getOrderQty().setScale(UnitConvertUtil.QTY_SCALE, RoundingMode.HALF_UP);
            BizSalesItem item = new BizSalesItem();
            item.setSalesId(salesId);
            item.setProductId(product.getId());
            item.setSpec(StringUtils.isEmpty(c.getSpec()) ? product.getSpec() : c.getSpec());
            item.setUnit(unit);
            item.setConvertRate(rate);
            item.setOrderQty(orderQty);
            item.setOrderBaseQty(UnitConvertUtil.toBaseQty(orderQty, rate));
            item.setSalePrice(price);
            item.setLineAmount(UnitConvertUtil.calcAmount(orderQty, price)); // 下单预估，发货按实出重算
            item.setRemark(c.getRemark());
            item.setCreateBy(username);
            item.setUpdateBy(username);
            result.add(item);
        }
        if (!priceChanges.isEmpty())
        {
            writeLog(orderNo, "PRICE_CHANGE", String.join("; ", priceChanges));
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(SalesOrderSaveCmd cmd)
    {
        if (cmd == null || cmd.getId() == null) { throw new ServiceException("订单ID不能为空", BizErrorCode.PARAM_INVALID); }
        BizSalesOrder order = orderMapper.selectForUpdate(cmd.getId());
        if (order == null) { throw new ServiceException("订单不存在", BizErrorCode.PARAM_INVALID); }
        if (!SalesOrderStatus.WAIT_AUDIT.name().equals(order.getStatus())
            && !SalesOrderStatus.WAIT_SORT.name().equals(order.getStatus()))
        {
            throw new ServiceException("仅待审核/待分拣订单可编辑", BizErrorCode.STATUS_ILLEGAL);
        }
        if (cmd.getItems() != null && !cmd.getItems().isEmpty())
        {
            List<BizSalesItem> items = buildItems(order.getId(), order.getCustomerId(), cmd.getItems(), currentUsername(), order.getOrderNo());
            itemMapper.deleteBySalesId(order.getId());
            itemMapper.insertBatch(items);
            BigDecimal total = BigDecimal.ZERO;
            for (BizSalesItem it : items) { total = total.add(nz(it.getLineAmount())); }
            order.setReceivableAmount(nonNegative(total.subtract(nz(order.getDiscountAmount()))));
        }
        if (cmd.getDeliveryDate() != null) { order.setDeliveryDate(parseDate(cmd.getDeliveryDate(), null)); }
        if (cmd.getDeliveryUserId() != null) { order.setDeliveryUserId(cmd.getDeliveryUserId()); }
        if (cmd.getDiscountAmount() != null) { order.setDiscountAmount(cmd.getDiscountAmount()); }
        if (cmd.getRemark() != null) { order.setRemark(cmd.getRemark()); }
        order.setUpdateBy(currentUsername());
        orderMapper.update(order);
        orderMapper.updateStatus(order);
    }

    @Override
    @Idempotent(bizType = "PRICE_CHANGE")
    @Transactional(rollbackFor = Exception.class)
    public void changePrice(SalesPriceChangeCmd cmd)
    {
        if (cmd == null || cmd.getItemId() == null || cmd.getSalePrice() == null || cmd.getSalePrice().signum() < 0)
        {
            throw new ServiceException("明细与单价不能为空且单价须非负", BizErrorCode.PARAM_INVALID);
        }
        BizSalesItem item = itemMapper.selectForUpdate(cmd.getItemId());
        if (item == null) { throw new ServiceException("订单明细不存在", BizErrorCode.PARAM_INVALID); }
        BizSalesOrder order = orderMapper.selectForUpdate(item.getSalesId());
        if (order == null) { throw new ServiceException("订单不存在", BizErrorCode.PARAM_INVALID); }
        if (!SalesOrderStatus.WAIT_AUDIT.name().equals(order.getStatus())
            && !SalesOrderStatus.WAIT_SORT.name().equals(order.getStatus()))
        {
            throw new ServiceException("仅待审核/待分拣订单可改价", BizErrorCode.STATUS_ILLEGAL);
        }
        BigDecimal oldPrice = nz(item.getSalePrice());
        BigDecimal newPrice = cmd.getSalePrice().setScale(2, RoundingMode.HALF_UP);
        BigDecimal qty = item.getActualQty() == null ? item.getOrderQty() : item.getActualQty();
        item.setSalePrice(newPrice);
        item.setLineAmount(UnitConvertUtil.calcAmount(qty, newPrice));
        item.setRemark(StringUtils.isEmpty(cmd.getReason()) ? item.getRemark() : cmd.getReason());
        item.setUpdateBy(currentUsername());
        itemMapper.update(item);
        BigDecimal total = nz(orderMapper.sumLineAmount(order.getId()));
        order.setReceivableAmount(nonNegative(total.subtract(nz(order.getDiscountAmount()))));
        orderMapper.updateStatus(order);
        idempotentMapper.updateBizNo(cmd.getRequestNo(), order.getOrderNo());
        writeLog(order.getOrderNo(), "PRICE_CHANGE", "明细 " + item.getId() + " 单价 "
            + oldPrice + " -> " + newPrice + "，原因：" + StringUtils.nvl(cmd.getReason(), "未填写"));
    }

    @Override
    @Idempotent(bizType = "SALES_AUDIT")
    @Transactional(rollbackFor = Exception.class)
    public void audit(Long id, String requestNo)
    {
        BizSalesOrder order = orderMapper.selectForUpdate(id);
        if (order == null) { throw new ServiceException("订单不存在", BizErrorCode.PARAM_INVALID); }
        assertTransition(order.getStatus(), SalesOrderStatus.WAIT_SORT.name());
        order.setStatus(SalesOrderStatus.WAIT_SORT.name());
        order.setUpdateBy(currentUsername());
        orderMapper.updateStatus(order);
        idempotentMapper.updateBizNo(requestNo, order.getOrderNo());
        writeLog(order.getOrderNo(), "AUDIT", "审核通过，进入待分拣");
    }

    @Override
    @Idempotent(bizType = "SALES_CANCEL")
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long id, SalesOrderCancelCmd cmd)
    {
        if (StringUtils.isEmpty(cmd == null ? null : cmd.getCancelReason()))
        {
            throw new ServiceException("取消原因不能为空", BizErrorCode.PARAM_INVALID);
        }
        BizSalesOrder order = orderMapper.selectForUpdate(id);
        if (order == null) { throw new ServiceException("订单不存在", BizErrorCode.PARAM_INVALID); }
        assertTransition(order.getStatus(), SalesOrderStatus.CANCELLED.name());
        // 取消须释放未释放的锁定量（F-11）
        List<BizSalesItem> items = itemMapper.selectBySalesId(id);
        for (BizSalesItem item : items)
        {
            BigDecimal locked = nz(item.getLockedQty());
            if (locked.signum() > 0 && item.getLockAreaId() != null)
            {
                BizInventoryChangeCmd unlock = new BizInventoryChangeCmd();
                unlock.setBizType(InventoryBizType.UNLOCK.code());
                unlock.setBizNo(order.getOrderNo());
                unlock.setProductId(item.getProductId());
                unlock.setAreaId(item.getLockAreaId());
                unlock.setLockDelta(locked.negate());
                unlock.setOperatorId(currentUserId());
                inventoryService.change(unlock);
                itemMapper.updateLock(item.getId(), BigDecimal.ZERO, item.getLockAreaId(), currentUsername());
            }
        }
        order.setStatus(SalesOrderStatus.CANCELLED.name());
        order.setCancelReason(cmd.getCancelReason());
        order.setUpdateBy(currentUsername());
        orderMapper.updateStatus(order);
        idempotentMapper.updateBizNo(cmd.getRequestNo(), order.getOrderNo());
        writeLog(order.getOrderNo(), "CANCEL", "取消原因：" + cmd.getCancelReason());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void remark(Long id, String remark)
    {
        BizSalesOrder order = orderMapper.selectForUpdate(id);
        if (order == null) { throw new ServiceException("订单不存在", BizErrorCode.PARAM_INVALID); }
        if (!SalesOrderStatus.DELIVERING.name().equals(order.getStatus())
            && !SalesOrderStatus.COMPLETED.name().equals(order.getStatus()))
        {
            throw new ServiceException("仅已发货订单可填写配送备注", BizErrorCode.STATUS_ILLEGAL);
        }
        order.setDeliveryRemark(remark);
        order.setUpdateBy(currentUsername());
        orderMapper.updateStatus(order);
        writeLog(order.getOrderNo(), "REMARK", "配送备注：" + remark);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void complete(Long id, String remark)
    {
        BizSalesOrder order = orderMapper.selectForUpdate(id);
        if (order == null) { throw new ServiceException("订单不存在", BizErrorCode.PARAM_INVALID); }
        assertTransition(order.getStatus(), SalesOrderStatus.COMPLETED.name());
        order.setStatus(SalesOrderStatus.COMPLETED.name());
        if (StringUtils.isNotEmpty(remark)) { order.setDeliveryRemark(remark); }
        order.setUpdateBy(currentUsername());
        orderMapper.updateStatus(order);
        writeLog(order.getOrderNo(), "CONFIRM", "配送员确认送达");
    }

    @Override
    public void assertTransition(String current, String target)
    {
        if (!SalesOrderStatus.assertTransition(current, target))
        {
            throw new ServiceException("订单状态不允许从 " + current + " 流转到 " + target,
                BizErrorCode.STATUS_ILLEGAL);
        }
    }

    private void writeLog(String bizNo, String action, String detail)
    {
        BizOperationLog log = new BizOperationLog();
        log.setOperatorId(currentUserId());
        log.setBizType("SALES");
        log.setBizNo(bizNo);
        log.setAction(action);
        log.setDetail(detail);
        logMapper.insert(log);
    }

    /** 支持 yyyy-MM-dd 与 yyyy-MM-dd HH:mm:ss 两种前端常见格式 */
    private Date parseDate(String text, Date defaultValue)
    {
        if (text == null || text.trim().isEmpty()) { return defaultValue; }
        String v = text.trim();
        String pattern = v.length() <= 10 ? "yyyy-MM-dd" : "yyyy-MM-dd HH:mm:ss";
        try
        {
            return new java.text.SimpleDateFormat(pattern).parse(v);
        }
        catch (java.text.ParseException e)
        {
            throw new ServiceException("日期格式不正确：" + v, BizErrorCode.PARAM_INVALID);
        }
    }

    private BigDecimal nz(BigDecimal v) { return v == null ? BigDecimal.ZERO : v; }
    private BigDecimal nonNegative(BigDecimal v) { return v.signum() < 0 ? BigDecimal.ZERO.setScale(2) : v.setScale(2, RoundingMode.HALF_UP); }
    private boolean eq(Long a, Long b) { return a != null && a.equals(b); }
}
