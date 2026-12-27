package com.ruoyi.biz.service.impl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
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
import com.ruoyi.biz.domain.bo.PurchaseCloseCmd;
import com.ruoyi.biz.domain.bo.PurchaseOrderSaveCmd;
import com.ruoyi.biz.domain.entity.BizArrivalRecord;
import com.ruoyi.biz.domain.entity.BizOperationLog;
import com.ruoyi.biz.domain.entity.BizProduct;
import com.ruoyi.biz.domain.entity.BizPurchaseItem;
import com.ruoyi.biz.domain.entity.BizPurchaseOrder;
import com.ruoyi.biz.domain.entity.BizSupplier;
import com.ruoyi.biz.enums.PurchaseOrderStatus;
import com.ruoyi.biz.mapper.BizArrivalRecordMapper;
import com.ruoyi.biz.mapper.BizOperationLogMapper;
import com.ruoyi.biz.mapper.BizProductMapper;
import com.ruoyi.biz.mapper.BizPurchaseItemMapper;
import com.ruoyi.biz.mapper.BizPurchaseOrderMapper;
import com.ruoyi.biz.mapper.BizSupplierMapper;
import com.ruoyi.biz.service.BaseBizService;
import com.ruoyi.biz.service.PurchaseService;
import com.ruoyi.biz.util.BillNoUtil;
import com.ruoyi.biz.util.UnitConvertUtil;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;

/**
 * 采购单服务（阶段 2 / WBS B5，设计文档 5.1 / 6.5 / 7.2）
 * 状态机、供应商停用校验、明细快照（录入单位 + 换算率）均在服务端强制。
 */
@Service
public class PurchaseServiceImpl extends BaseBizService implements PurchaseService
{
    private static final Map<String, Set<String>> TRANSITIONS = new HashMap<>();
    static
    {
        TRANSITIONS.put(PurchaseOrderStatus.WAIT_ARRIVAL.name(), new HashSet<>(Arrays.asList(
            "PARTIAL_ARRIVAL", "COMPLETED", "REJECT_CLOSED", "CANCELLED", "PARTIAL_CLOSED")));
        TRANSITIONS.put(PurchaseOrderStatus.PARTIAL_ARRIVAL.name(), new HashSet<>(Arrays.asList(
            "COMPLETED", "PARTIAL_CLOSED", "REJECT_CLOSED")));
    }

    @Autowired private BizPurchaseOrderMapper orderMapper;
    @Autowired private BizPurchaseItemMapper itemMapper;
    @Autowired private BizSupplierMapper supplierMapper;
    @Autowired private BizProductMapper productMapper;
    @Autowired private BizArrivalRecordMapper arrivalMapper;
    @Autowired private BizOperationLogMapper logMapper;
    @Autowired private BillNoUtil billNoUtil;

    @Override
    public List<BizPurchaseOrder> selectList(BizPurchaseOrder query)
    {
        return orderMapper.selectList(query);
    }

    @Override
    public BizPurchaseOrder selectById(Long id)
    {
        return orderMapper.selectById(id);
    }

    @Override
    public List<BizPurchaseItem> selectItems(Long purchaseId)
    {
        return itemMapper.selectByPurchaseId(purchaseId);
    }

    @Override
    public List<BizPurchaseOrder> selectWaitArrival()
    {
        return orderMapper.selectWaitArrival();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long save(PurchaseOrderSaveCmd cmd)
    {
        if (cmd == null || cmd.getSupplierId() == null)
        {
            throw new ServiceException("供应商不能为空", BizErrorCode.PARAM_INVALID);
        }
        BizSupplier supplier = supplierMapper.selectById(cmd.getSupplierId());
        if (supplier == null)
        {
            throw new ServiceException("供应商不存在", BizErrorCode.PARAM_INVALID);
        }
        if (!BizConstants.STATUS_NORMAL.equals(supplier.getStatus()))
        {
            throw new ServiceException("供应商已停用，不可被新采购单引用", BizErrorCode.PARAM_INVALID);
        }
        List<BizPurchaseItem> items = normalizeItems(cmd.getItems());
        String username = currentUsername();

        BizPurchaseOrder order;
        boolean isNew = cmd.getId() == null;
        if (isNew)
        {
            order = new BizPurchaseOrder();
            order.setOrderNo(billNoUtil.next(BillPrefix.CG));
            order.setStatus(PurchaseOrderStatus.WAIT_ARRIVAL.name());
            order.setOrderTime(cmd.getOrderTime() == null ? new Date() : cmd.getOrderTime());
            order.setPurchaserId(cmd.getPurchaserId() == null ? currentUserId() : cmd.getPurchaserId());
            order.setCreateBy(username);
        }
        else
        {
            order = orderMapper.selectForUpdate(cmd.getId());
            if (order == null)
            {
                throw new ServiceException("采购单不存在", BizErrorCode.PARAM_INVALID);
            }
            if (!PurchaseOrderStatus.WAIT_ARRIVAL.name().equals(order.getStatus()))
            {
                throw new ServiceException("仅待到货状态可修改采购单", BizErrorCode.STATUS_ILLEGAL);
            }
        }
        order.setSupplierId(cmd.getSupplierId());
        order.setRemark(cmd.getRemark());
        order.setUpdateBy(username);

        BigDecimal total = BigDecimal.ZERO.setScale(UnitConvertUtil.AMOUNT_SCALE);
        List<BizPurchaseItem> toInsert = new ArrayList<>();
        for (BizPurchaseItem item : items)
        {
            BizProduct product = productMapper.selectById(item.getProductId());
            if (product == null)
            {
                throw new ServiceException("商品不存在：" + item.getProductId(), BizErrorCode.PARAM_INVALID);
            }
            if (!BizConstants.STATUS_NORMAL.equals(product.getStatus()))
            {
                throw new ServiceException("商品已停用：" + product.getName(), BizErrorCode.PARAM_INVALID);
            }
            // 换算率以商品档案为准：录入单位等于辅助单位时用商品换算率，否则按基本单位 1.000
            BigDecimal rate = StringUtils.isNotEmpty(product.getAuxUnit())
                && StringUtils.equals(product.getAuxUnit(), item.getUnit())
                && product.getConvertRate() != null
                    ? product.getConvertRate() : BigDecimal.ONE;
            item.setConvertRate(rate.setScale(UnitConvertUtil.QTY_SCALE));
            item.setSpec(product.getSpec());
            item.setOrderBaseQty(UnitConvertUtil.toBaseQty(item.getOrderQty(), rate));
            item.setAmount(UnitConvertUtil.calcAmount(item.getOrderQty(), item.getPurchasePrice()));
            item.setCreateBy(username);
            item.setUpdateBy(username);
            total = total.add(item.getAmount());
            toInsert.add(item);
        }
        order.setTotalAmount(total);

        if (isNew)
        {
            orderMapper.insert(order);
        }
        else
        {
            orderMapper.update(order);
            // WAIT_ARRIVAL 时累计到货必为 0，可安全重建明细快照
            itemMapper.deleteByPurchaseId(order.getId());
        }
        for (BizPurchaseItem item : toInsert)
        {
            item.setPurchaseId(order.getId());
        }
        itemMapper.insertBatch(toInsert);
        log(order.getOrderNo(), isNew ? "CREATE" : "UPDATE", "采购单明细 " + toInsert.size() + " 行，金额 " + total);
        return order.getId();
    }

    @Override
    @Idempotent(bizType = "PURCHASE_CLOSE")
    @Transactional(rollbackFor = Exception.class)
    public void close(Long id, PurchaseCloseCmd cmd)
    {
        if (cmd == null || StringUtils.isEmpty(cmd.getCloseReason()))
        {
            throw new ServiceException("人工关闭必须填写关闭原因", BizErrorCode.PARAM_INVALID);
        }
        BizPurchaseOrder order = orderMapper.selectForUpdate(id);
        if (order == null)
        {
            throw new ServiceException("采购单不存在", BizErrorCode.PARAM_INVALID);
        }
        assertTransition(order.getStatus(), PurchaseOrderStatus.PARTIAL_CLOSED.name());
        order.setStatus(PurchaseOrderStatus.PARTIAL_CLOSED.name());
        order.setCloseReason(cmd.getCloseReason());
        order.setUpdateBy(currentUsername());
        orderMapper.updateStatus(order);
        log(order.getOrderNo(), "CANCEL", "人工关闭：" + cmd.getCloseReason());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteById(Long id)
    {
        BizPurchaseOrder order = orderMapper.selectForUpdate(id);
        if (order == null)
        {
            throw new ServiceException("采购单不存在", BizErrorCode.PARAM_INVALID);
        }
        if (!PurchaseOrderStatus.WAIT_ARRIVAL.name().equals(order.getStatus()))
        {
            throw new ServiceException("已有到货或已关闭的采购单不可删除", BizErrorCode.STATUS_ILLEGAL);
        }
        List<BizArrivalRecord> arrivals = arrivalMapper.selectByPurchaseId(id);
        if (arrivals != null && !arrivals.isEmpty())
        {
            throw new ServiceException("已存在到货登记的采购单不可删除", BizErrorCode.STATUS_ILLEGAL);
        }
        itemMapper.deleteByPurchaseId(id);
        int rows = orderMapper.deleteById(id);
        log(order.getOrderNo(), "CANCEL", "删除采购单");
        return rows;
    }

    @Override
    public void assertTransition(String current, String target)
    {
        Set<String> allowed = TRANSITIONS.get(current);
        if (allowed == null || !allowed.contains(target))
        {
            throw new ServiceException("单据当前状态不允许该操作（" + current + " → " + target + "）",
                BizErrorCode.STATUS_ILLEGAL);
        }
    }

    private List<BizPurchaseItem> normalizeItems(List<BizPurchaseItem> items)
    {
        if (items == null || items.isEmpty())
        {
            throw new ServiceException("采购明细不能为空", BizErrorCode.PARAM_INVALID);
        }
        for (BizPurchaseItem item : items)
        {
            if (item.getProductId() == null || item.getOrderQty() == null || item.getPurchasePrice() == null)
            {
                throw new ServiceException("明细的商品/数量/单价不能为空", BizErrorCode.PARAM_INVALID);
            }
            if (item.getOrderQty().signum() <= 0 || item.getPurchasePrice().signum() < 0)
            {
                throw new ServiceException("明细数量须大于 0 且单价不能为负", BizErrorCode.PARAM_INVALID);
            }
            if (StringUtils.isEmpty(item.getUnit()))
            {
                throw new ServiceException("明细录入单位不能为空", BizErrorCode.PARAM_INVALID);
            }
        }
        return items;
    }

    private void log(String bizNo, String action, String detail)
    {
        BizOperationLog record = new BizOperationLog();
        record.setOperatorId(currentUserId());
        record.setBizType("PURCHASE");
        record.setBizNo(bizNo);
        record.setAction(action);
        record.setDetail(detail);
        logMapper.insert(record);
    }
}
