package com.ruoyi.biz.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.biz.annotation.Idempotent;
import com.ruoyi.biz.constant.BillPrefix;
import com.ruoyi.biz.constant.BizConstants;
import com.ruoyi.biz.constant.BizErrorCode;
import com.ruoyi.biz.domain.bo.BizInventoryChangeCmd;
import com.ruoyi.biz.domain.bo.DeliverConfirmCmd;
import com.ruoyi.biz.domain.entity.BizInventory;
import com.ruoyi.biz.domain.entity.BizOperationLog;
import com.ruoyi.biz.domain.entity.BizSalesItem;
import com.ruoyi.biz.domain.entity.BizSalesOrder;
import com.ruoyi.biz.domain.entity.BizStockOut;
import com.ruoyi.biz.domain.entity.BizStockOutItem;
import com.ruoyi.biz.enums.InventoryBizType;
import com.ruoyi.biz.enums.SalesOrderStatus;
import com.ruoyi.biz.enums.SettlementStatus;
import com.ruoyi.biz.mapper.BizIdempotentMapper;
import com.ruoyi.biz.mapper.BizInventoryMapper;
import com.ruoyi.biz.mapper.BizOperationLogMapper;
import com.ruoyi.biz.mapper.BizPaymentRecordMapper;
import com.ruoyi.biz.mapper.BizSalesItemMapper;
import com.ruoyi.biz.mapper.BizSalesOrderMapper;
import com.ruoyi.biz.mapper.BizStockOutItemMapper;
import com.ruoyi.biz.mapper.BizStockOutMapper;
import com.ruoyi.biz.service.BaseBizService;
import com.ruoyi.biz.service.InventoryService;
import com.ruoyi.biz.service.SalesOrderService;
import com.ruoyi.biz.service.StockOutService;
import com.ruoyi.biz.util.BillNoUtil;
import com.ruoyi.biz.util.UnitConvertUtil;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;

/**
 * 发货确认（设计文档 6.6，阶段 3 / WBS B6）
 * 同一事务：释放锁定 → 扣实物并结转成本 → 按实出重算应收 → 生成 CK 出库单与明细 → 状态流转。
 * 幂等 DELIVER；并发由订单行锁 + 库存行锁 + version 乐观锁保证不超卖。
 */
@Service
public class StockOutServiceImpl extends BaseBizService implements StockOutService
{
    @Autowired private BizSalesOrderMapper orderMapper;
    @Autowired private BizSalesItemMapper itemMapper;
    @Autowired private BizStockOutMapper stockOutMapper;
    @Autowired private BizStockOutItemMapper stockOutItemMapper;
    @Autowired private BizInventoryMapper inventoryMapper;
    @Autowired private BizPaymentRecordMapper paymentMapper;
    @Autowired private BizIdempotentMapper idempotentMapper;
    @Autowired private BizOperationLogMapper logMapper;
    @Autowired private BillNoUtil billNoUtil;
    @Autowired private InventoryService inventoryService;
    @Autowired private SalesOrderService salesOrderService;

    @Override
    @Idempotent(bizType = "DELIVER")
    @Transactional(rollbackFor = Exception.class)
    public BizStockOut confirm(DeliverConfirmCmd cmd)
    {
        if (cmd == null || cmd.getSalesId() == null)
        {
            throw new ServiceException("销售订单不能为空", BizErrorCode.PARAM_INVALID);
        }
        BizSalesOrder order = orderMapper.selectForUpdate(cmd.getSalesId());
        if (order == null) { throw new ServiceException("销售订单不存在", BizErrorCode.PARAM_INVALID); }
        salesOrderService.assertTransition(order.getStatus(), SalesOrderStatus.DELIVERING.name());
        List<BizSalesItem> items = itemMapper.selectBySalesId(order.getId());
        if (items.isEmpty()) { throw new ServiceException("订单无明细，无法发货", BizErrorCode.PARAM_INVALID); }
        for (BizSalesItem it : items)
        {
            if (it.getActualBaseQty() == null || it.getLockAreaId() == null)
            {
                throw new ServiceException("明细 " + it.getId() + " 未录入实出数量或未预占库区",
                    BizErrorCode.STATUS_ILLEGAL);
            }
        }
        Date now = new Date();
        String username = currentUsername();
        Long operatorId = currentUserId();
        String stockOutNo = billNoUtil.next(BillPrefix.CK);

        // 出库单 total_amount 为 NOT NULL，插入前按实出数量与订单单价预估应收（循环后复核）
        BigDecimal preTotal = BigDecimal.ZERO;
        for (BizSalesItem it : items)
        {
            preTotal = preTotal.add(UnitConvertUtil.calcAmount(nz(it.getActualQty()), nz(it.getSalePrice())));
        }
        BigDecimal estimatedReceivable = nonNegative(preTotal.subtract(nz(order.getDiscountAmount())));

        BizStockOut out = new BizStockOut();
        out.setStockOutNo(stockOutNo);
        out.setSalesId(order.getId());
        out.setCustomerId(order.getCustomerId());
        out.setOutTime(now);
        out.setOperatorId(operatorId);
        out.setTotalAmount(estimatedReceivable);
        out.setCreateBy(username);
        out.setUpdateBy(username);
        stockOutMapper.insert(out);

        BigDecimal totalLine = BigDecimal.ZERO;
        for (BizSalesItem item : items)
        {
            BigDecimal actualBase = nz(item.getActualBaseQty());
            BigDecimal locked = nz(item.getLockedQty());
            Long areaId = item.getLockAreaId();

            // 1. 实出超过预占量时先追加锁定，校验可用量
            if (actualBase.compareTo(locked) > 0)
            {
                BigDecimal extra = actualBase.subtract(locked);
                BizInventory inv = inventoryMapper.selectByProductArea(item.getProductId(), areaId,
                    BizConstants.DEFAULT_BATCH_NO);
                BigDecimal available = inv == null ? BigDecimal.ZERO
                    : nz(inv.getQty()).subtract(nz(inv.getLockQty()));
                if (available.compareTo(extra) < 0)
                {
                    throw new ServiceException("实出数量超过可用库存", BizErrorCode.STOCK_NOT_ENOUGH);
                }
                change(InventoryBizType.LOCK, stockOutNo, item.getProductId(), areaId,
                    BigDecimal.ZERO, extra, BigDecimal.ZERO, BigDecimal.ZERO, operatorId);
                locked = actualBase;
            }
            // 2. 释放该明细全部锁定
            if (locked.signum() > 0)
            {
                change(InventoryBizType.UNLOCK, stockOutNo, item.getProductId(), areaId,
                    BigDecimal.ZERO, locked.negate(), BigDecimal.ZERO, BigDecimal.ZERO, operatorId);
                itemMapper.updateLock(item.getId(), BigDecimal.ZERO, areaId, username);
            }
            // 3. 扣减实物并结转成本（单位成本取出库时点的移动加权平均）
            BizInventory inv = inventoryMapper.selectByProductArea(item.getProductId(), areaId,
                BizConstants.DEFAULT_BATCH_NO);
            BigDecimal unitCost = inv == null ? BigDecimal.ZERO : nz(inv.getAvgCost());
            BigDecimal costAmount = UnitConvertUtil.calcAmount(actualBase, unitCost);
            if (actualBase.signum() > 0)
            {
                change(InventoryBizType.STOCK_OUT, stockOutNo, item.getProductId(), areaId,
                    actualBase.negate(), BigDecimal.ZERO, unitCost, costAmount, operatorId);
            }
            // 4. 重算行应收 = 实出数量（录入单位）× 订单单价
            BigDecimal actualQty = nz(item.getActualQty());
            BigDecimal lineAmount = UnitConvertUtil.calcAmount(actualQty, nz(item.getSalePrice()));
            itemMapper.updateActual(item.getId(), actualQty, actualBase, lineAmount, username);
            totalLine = totalLine.add(lineAmount);

            BizStockOutItem outItem = new BizStockOutItem();
            outItem.setStockOutId(out.getId());
            outItem.setSalesItemId(item.getId());
            outItem.setProductId(item.getProductId());
            outItem.setAreaId(areaId);
            outItem.setOutQty(actualBase);
            outItem.setUnitCost(unitCost);
            outItem.setCostAmount(costAmount);
            outItem.setSalePrice(nz(item.getSalePrice()));
            outItem.setLineAmount(lineAmount);
            outItem.setCreateBy(username);
            outItem.setUpdateBy(username);
            stockOutItemMapper.insert(outItem);
        }

        BigDecimal receivable = nonNegative(totalLine.subtract(nz(order.getDiscountAmount())));
        if (receivable.compareTo(estimatedReceivable) != 0)
        {
            throw new ServiceException("应收重算不一致，请重试", BizErrorCode.CONCURRENT_CONFLICT);
        }
        // 5. 状态流转与应收重算
        order.setStatus(SalesOrderStatus.DELIVERING.name());
        order.setDeliverTime(now);           // 账期起算依据
        order.setReceivableAmount(receivable);
        if (cmd.getDeliveryUserId() != null) { order.setDeliveryUserId(cmd.getDeliveryUserId()); }
        if (StringUtils.isNotEmpty(cmd.getRemark())) { order.setDeliveryRemark(cmd.getRemark()); }
        BigDecimal paid = nz(paymentMapper.sumBySalesId(order.getId()));
        order.setSettlementStatus(SettlementStatus.of(receivable, paid).name());
        order.setUpdateBy(username);
        orderMapper.updateStatus(order);

        idempotentMapper.updateBizNo(cmd.getRequestNo(), stockOutNo);
        BizOperationLog log = new BizOperationLog();
        log.setOperatorId(operatorId);
        log.setBizType("STOCK_OUT");
        log.setBizNo(stockOutNo);
        log.setAction("CONFIRM");
        log.setDetail("发货确认：订单 " + order.getOrderNo() + "，明细 " + items.size()
            + " 行，应收按实出重算为 " + receivable);
        logMapper.insert(log);
        return out;
    }

    private void change(InventoryBizType type, String bizNo, Long productId, Long areaId,
                        BigDecimal qtyDelta, BigDecimal lockDelta, BigDecimal unitCost,
                        BigDecimal amount, Long operatorId)
    {
        BizInventoryChangeCmd c = new BizInventoryChangeCmd();
        c.setBizType(type.code());
        c.setBizNo(bizNo);
        c.setProductId(productId);
        c.setAreaId(areaId);
        c.setQtyDelta(qtyDelta);
        c.setLockDelta(lockDelta);
        c.setUnitCost(unitCost);
        c.setAmount(amount);
        c.setOperatorId(operatorId);
        inventoryService.change(c);
    }

    @Override
    public BizStockOut selectById(Long id)
    {
        BizStockOut out = stockOutMapper.selectById(id);
        if (out != null) { out.setItems(stockOutItemMapper.selectByStockOutId(id)); }
        return out;
    }

    @Override
    public List<BizStockOut> selectList(BizStockOut query) { return stockOutMapper.selectList(query); }

    private BigDecimal nz(BigDecimal v) { return v == null ? BigDecimal.ZERO : v; }
    private BigDecimal nonNegative(BigDecimal v)
    {
        return v.signum() < 0 ? BigDecimal.ZERO.setScale(2) : v.setScale(2, RoundingMode.HALF_UP);
    }
}
