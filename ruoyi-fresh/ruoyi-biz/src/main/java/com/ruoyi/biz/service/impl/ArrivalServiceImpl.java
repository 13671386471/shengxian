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
import com.ruoyi.biz.domain.bo.ArrivalSubmitDTO;
import com.ruoyi.biz.domain.bo.BizInventoryChangeCmd;
import com.ruoyi.biz.domain.entity.BizArrivalRecord;
import com.ruoyi.biz.domain.entity.BizOperationLog;
import com.ruoyi.biz.domain.entity.BizPurchaseItem;
import com.ruoyi.biz.domain.entity.BizPurchaseOrder;
import com.ruoyi.biz.domain.entity.BizStockIn;
import com.ruoyi.biz.domain.entity.BizStockInItem;
import com.ruoyi.biz.domain.entity.BizWarehouseArea;
import com.ruoyi.biz.enums.InventoryBizType;
import com.ruoyi.biz.enums.PurchaseOrderStatus;
import com.ruoyi.biz.mapper.BizArrivalRecordMapper;
import com.ruoyi.biz.mapper.BizIdempotentMapper;
import com.ruoyi.biz.mapper.BizOperationLogMapper;
import com.ruoyi.biz.mapper.BizPurchaseItemMapper;
import com.ruoyi.biz.mapper.BizPurchaseOrderMapper;
import com.ruoyi.biz.mapper.BizStockInItemMapper;
import com.ruoyi.biz.mapper.BizStockInMapper;
import com.ruoyi.biz.mapper.BizWarehouseAreaMapper;
import com.ruoyi.biz.service.ArrivalService;
import com.ruoyi.biz.service.BaseBizService;
import com.ruoyi.biz.service.InventoryService;
import com.ruoyi.biz.service.PurchaseService;
import com.ruoyi.biz.util.BillNoUtil;
import com.ruoyi.biz.util.UnitConvertUtil;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;

/**
 * 到货登记（设计文档 6.5）
 * 单事务：幂等 → 校验 → DH 到货单 → RK 入库单与明细 → InventoryService.change →
 *        回写采购明细累计量 → 按 5.1 规则回写采购单状态 → 幂等单号/操作日志。
 * 刻意不提供 update / delete（F-06 到货登记防改）。
 */
@Service
public class ArrivalServiceImpl extends BaseBizService implements ArrivalService
{
    @Autowired private BizArrivalRecordMapper arrivalMapper;
    @Autowired private BizPurchaseItemMapper itemMapper;
    @Autowired private BizPurchaseOrderMapper orderMapper;
    @Autowired private BizStockInMapper stockInMapper;
    @Autowired private BizStockInItemMapper stockInItemMapper;
    @Autowired private BizWarehouseAreaMapper areaMapper;
    @Autowired private BizIdempotentMapper idempotentMapper;
    @Autowired private BizOperationLogMapper logMapper;
    @Autowired private BillNoUtil billNoUtil;
    @Autowired private InventoryService inventoryService;
    @Autowired private PurchaseService purchaseService;

    @Override
    @Idempotent(bizType = "ARRIVAL")
    @Transactional(rollbackFor = Exception.class)
    public BizArrivalRecord submit(ArrivalSubmitDTO dto)
    {
        if (dto == null || dto.getPurchaseItemId() == null
            || dto.getArrivalQty() == null || dto.getArrivalQty().signum() <= 0)
        {
            throw new ServiceException("到货明细/到货数量不能为空且数量须大于 0", BizErrorCode.PARAM_INVALID);
        }
        // 1. 行锁读取采购明细与采购单，杜绝并发超收
        BizPurchaseItem item = itemMapper.selectForUpdate(dto.getPurchaseItemId());
        if (item == null)
        {
            throw new ServiceException("采购明细不存在", BizErrorCode.PARAM_INVALID);
        }
        BizPurchaseOrder order = orderMapper.selectForUpdate(item.getPurchaseId());
        if (order == null)
        {
            throw new ServiceException("采购单不存在", BizErrorCode.PARAM_INVALID);
        }
        if (PurchaseOrderStatus.isTerminal(order.getStatus()))
        {
            throw new ServiceException("采购单当前状态不允许到货登记（" + order.getStatus() + "）",
                BizErrorCode.STATUS_ILLEGAL);
        }
        // 小程序简化到货登记可不传库区，服务端自动取第一个正常库区（默认库区）
        Long areaId = dto.getAreaId();
        if (areaId == null)
        {
            BizWarehouseArea areaQuery = new BizWarehouseArea();
            areaQuery.setStatus(BizConstants.STATUS_NORMAL);
            List<BizWarehouseArea> areas = areaMapper.selectList(areaQuery);
            if (areas == null || areas.isEmpty())
            {
                throw new ServiceException("未配置可用的入库库区", BizErrorCode.PARAM_INVALID);
            }
            // 默认库区固定取 id 最小的正常库区（常温区），不受 Mapper 排序影响
            areaId = areas.stream()
                .min(java.util.Comparator.comparing(BizWarehouseArea::getId))
                .get().getId();
        }
        BizWarehouseArea area = areaMapper.selectById(areaId);
        if (area == null || !BizConstants.STATUS_NORMAL.equals(area.getStatus()))
        {
            throw new ServiceException("入库库区不存在或已停用", BizErrorCode.PARAM_INVALID);
        }

        // 2. 数量约束：arrival = loss + reject + in，三者均 >= 0（D-01）
        BigDecimal arrivalQty = qty(dto.getArrivalQty());
        BigDecimal lossQty = qty(dto.getLossQty());
        BigDecimal rejectQty = qty(dto.getRejectQty());
        if (lossQty.signum() < 0 || rejectQty.signum() < 0)
        {
            throw new ServiceException("损耗与拒收数量不能为负", BizErrorCode.PARAM_INVALID);
        }
        BigDecimal inQty = arrivalQty.subtract(lossQty).subtract(rejectQty)
            .setScale(UnitConvertUtil.QTY_SCALE, RoundingMode.HALF_UP);
        if (inQty.signum() < 0)
        {
            throw new ServiceException("损耗 + 拒收不能超过到货数量", BizErrorCode.PARAM_INVALID);
        }
        if (dto.getInQty() != null && qty(dto.getInQty()).compareTo(inQty) != 0)
        {
            throw new ServiceException("实际入库数量须等于到货 − 损耗 − 拒收", BizErrorCode.PARAM_INVALID);
        }
        String quality = StringUtils.isEmpty(dto.getQualityResult()) ? "QUALIFIED" : dto.getQualityResult();
        if (("REJECT".equals(quality) || "UNQUALIFIED".equals(quality)) && inQty.signum() != 0)
        {
            throw new ServiceException("拒收/不合格时实际入库必须为 0", BizErrorCode.PARAM_INVALID);
        }
        // CONCESSION（让步接收）视同合格入库，不折价 —— F-05
        if (lossQty.signum() > 0)
        {
            if (StringUtils.isEmpty(dto.getLossBearer()))
            {
                throw new ServiceException("存在损耗时必须填写损耗承担方", BizErrorCode.PARAM_INVALID);
            }
            if (!"COST".equals(dto.getLossBearer()) && !"SUPPLIER".equals(dto.getLossBearer()))
            {
                throw new ServiceException("损耗承担方仅支持 COST / SUPPLIER", BizErrorCode.PARAM_INVALID);
            }
            if (StringUtils.isEmpty(dto.getLossReason()))
            {
                throw new ServiceException("存在损耗时必须填写损耗原因", BizErrorCode.PARAM_INVALID);
            }
        }

        // 3. 超收校验（B1004），并在回写时以原子 UPDATE 二次保证
        if (item.getArrivedBaseQty().add(arrivalQty).compareTo(item.getOrderBaseQty()) > 0)
        {
            throw new ServiceException("累计到货不允许超过采购量（剩余 "
                + item.getOrderBaseQty().subtract(item.getArrivedBaseQty()) + "）", BizErrorCode.OVER_RECEIPT);
        }

        // 4. 单位成本 = 录入单位采购单价 / 换算率（4 位）
        BigDecimal unitCost = UnitConvertUtil.toCost(item.getPurchasePrice(), item.getConvertRate());
        BigDecimal amount = UnitConvertUtil.calcAmount(inQty, unitCost);
        Date now = new Date();
        Date arrivalTime = dto.getArrivalTime() == null ? now : dto.getArrivalTime();
        String username = currentUsername();
        Long operatorId = currentUserId();
        String arrivalNo = billNoUtil.next(BillPrefix.DH);
        String stockInNo = billNoUtil.next(BillPrefix.RK);

        // 5. DH 到货登记
        BizArrivalRecord arrival = new BizArrivalRecord();
        arrival.setArrivalNo(arrivalNo);
        arrival.setPurchaseId(order.getId());
        arrival.setPurchaseItemId(item.getId());
        arrival.setProductId(item.getProductId());
        arrival.setAreaId(area.getId());
        arrival.setArrivalQty(arrivalQty);
        arrival.setLossQty(lossQty);
        arrival.setLossReason(dto.getLossReason());
        arrival.setLossBearer(dto.getLossBearer());
        arrival.setQualityResult(quality);
        arrival.setRejectQty(rejectQty);
        arrival.setRejectReason(dto.getRejectReason());
        arrival.setInQty(inQty);
        arrival.setSettleQty(inQty); // 可结算数量 = 实际入库，拒收不可结算
        arrival.setUnitCost(unitCost);
        arrival.setArrivalTime(arrivalTime);
        arrival.setArrivedBy(operatorId);
        arrival.setRemark(dto.getRemark());
        arrival.setCreateBy(username);
        arrival.setUpdateBy(username);
        arrivalMapper.insert(arrival);

        // 6. RK 入库单与明细（始终与到货单一一对应，作为打印数据源）
        BizStockIn stockIn = new BizStockIn();
        stockIn.setStockInNo(stockInNo);
        stockIn.setArrivalId(arrival.getId());
        stockIn.setPurchaseId(order.getId());
        stockIn.setSupplierId(order.getSupplierId());
        stockIn.setInTime(arrivalTime);
        stockIn.setOperatorId(operatorId);
        stockIn.setCreateBy(username);
        stockIn.setUpdateBy(username);
        stockInMapper.insert(stockIn);

        BizStockInItem inItem = new BizStockInItem();
        inItem.setStockInId(stockIn.getId());
        inItem.setArrivalRecordId(arrival.getId());
        inItem.setProductId(item.getProductId());
        inItem.setAreaId(area.getId());
        inItem.setInQty(inQty);
        inItem.setUnitCost(unitCost);
        inItem.setAmount(amount);
        inItem.setCreateBy(username);
        inItem.setUpdateBy(username);
        stockInItemMapper.insert(inItem);

        arrival.setStockInId(stockIn.getId());
        arrivalMapper.updateStockInId(arrival);

        // 7. 库存变动唯一入口；仅实际入库 > 0 时变动实物
        if (inQty.signum() > 0)
        {
            BizInventoryChangeCmd cmd = new BizInventoryChangeCmd();
            cmd.setBizType(InventoryBizType.STOCK_IN.code());
            cmd.setBizNo(stockInNo);
            cmd.setProductId(item.getProductId());
            cmd.setAreaId(area.getId());
            cmd.setQtyDelta(inQty);
            cmd.setLockDelta(BigDecimal.ZERO);
            cmd.setUnitCost(unitCost);
            cmd.setAmount(amount);
            cmd.setOperatorId(operatorId);
            inventoryService.change(cmd);
        }

        // 8. 回写明细累计量（原子条件更新拦截并发超收）
        int updated = itemMapper.increaseArrived(item.getId(), arrivalQty, inQty, username);
        if (updated == 0)
        {
            throw new ServiceException("累计到货不允许超过采购量", BizErrorCode.OVER_RECEIPT);
        }

        // 9. 按 5.1 规则回写采购单状态（同一事务内读取已回写的明细）
        refreshOrderStatus(order);

        // 10. 幂等记录回填单号 + 业务操作日志
        idempotentMapper.updateBizNo(dto.getRequestNo(), arrivalNo);
        BizOperationLog log = new BizOperationLog();
        log.setOperatorId(operatorId);
        log.setBizType("ARRIVAL");
        log.setBizNo(arrivalNo);
        log.setAction("SUBMIT");
        log.setDetail("到货 " + arrivalQty + " / 损耗 " + lossQty + " / 拒收 " + rejectQty
            + " / 入库 " + inQty + "，入库单 " + stockInNo);
        logMapper.insert(log);

        return arrival;
    }

    private void refreshOrderStatus(BizPurchaseOrder order)
    {
        List<BizPurchaseItem> items = itemMapper.selectByPurchaseId(order.getId());
        if (items == null || items.isEmpty())
        {
            return;
        }
        boolean allArrived = true;
        BigDecimal totalArrived = BigDecimal.ZERO;
        BigDecimal totalIn = BigDecimal.ZERO;
        for (BizPurchaseItem it : items)
        {
            if (it.getArrivedBaseQty() == null || it.getArrivedBaseQty().compareTo(it.getOrderBaseQty()) < 0)
            {
                allArrived = false;
            }
            totalArrived = totalArrived.add(nz(it.getArrivedBaseQty()));
            totalIn = totalIn.add(nz(it.getInBaseQty()));
        }
        String target;
        if (allArrived)
        {
            target = totalIn.signum() == 0
                ? PurchaseOrderStatus.REJECT_CLOSED.name() : PurchaseOrderStatus.COMPLETED.name();
        }
        else if (totalArrived.signum() > 0)
        {
            target = PurchaseOrderStatus.PARTIAL_ARRIVAL.name();
        }
        else
        {
            return;
        }
        if (!target.equals(order.getStatus()))
        {
            purchaseService.assertTransition(order.getStatus(), target);
            BizPurchaseOrder update = new BizPurchaseOrder();
            update.setId(order.getId());
            update.setStatus(target);
            update.setUpdateBy(currentUsername());
            orderMapper.updateStatus(update);
        }
    }

    @Override
    public BizArrivalRecord selectById(Long id)
    {
        return arrivalMapper.selectById(id);
    }

    @Override
    public List<BizArrivalRecord> selectList(BizArrivalRecord query)
    {
        return arrivalMapper.selectList(query);
    }

    @Override
    public List<BizArrivalRecord> selectByPurchaseId(Long purchaseId)
    {
        return arrivalMapper.selectByPurchaseId(purchaseId);
    }

    private BigDecimal qty(BigDecimal value)
    {
        return (value == null ? BigDecimal.ZERO : value)
            .setScale(UnitConvertUtil.QTY_SCALE, RoundingMode.HALF_UP);
    }

    private BigDecimal nz(BigDecimal value)
    {
        return value == null ? BigDecimal.ZERO : value;
    }
}
