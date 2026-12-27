package com.ruoyi.biz.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.biz.constant.BizConstants;
import com.ruoyi.biz.constant.BizErrorCode;
import com.ruoyi.biz.domain.bo.BizInventoryChangeCmd;
import com.ruoyi.biz.enums.InventoryBizType;
import com.ruoyi.biz.domain.entity.BizInventory;
import com.ruoyi.biz.domain.entity.BizInventoryFlow;
import com.ruoyi.biz.mapper.BizInventoryFlowMapper;
import com.ruoyi.biz.mapper.BizInventoryMapper;
import com.ruoyi.biz.mapper.BizWarehouseAreaMapper;
import com.ruoyi.biz.service.InventoryService;
import com.ruoyi.biz.util.UnitConvertUtil;
import com.ruoyi.common.exception.ServiceException;

/**
 * 库存变动统一实现（设计文档 6.4）
 * 行锁 SELECT ... FOR UPDATE + version 乐观锁 + 同事务写 append-only 流水。
 */
@Service
public class InventoryServiceImpl implements InventoryService
{
    @Autowired
    private BizInventoryMapper inventoryMapper;

    @Autowired
    private BizInventoryFlowMapper flowMapper;

    @Autowired
    private BizWarehouseAreaMapper areaMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void change(BizInventoryChangeCmd cmd)
    {
        doChange(cmd);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeBatch(List<BizInventoryChangeCmd> cmds)
    {
        if (cmds == null || cmds.isEmpty())
        {
            return;
        }
        // 按 productId 升序、areaId 升序锁定，杜绝死锁
        cmds.stream()
            .sorted(Comparator.comparing(BizInventoryChangeCmd::getProductId)
                              .thenComparing(BizInventoryChangeCmd::getAreaId))
            .forEach(this::doChange);
    }

    private boolean isCheckAdjust(String bizType)
    {
        return InventoryBizType.CHECK_GAIN.code().equals(bizType)
            || InventoryBizType.CHECK_LOSS.code().equals(bizType);
    }

    private void doChange(BizInventoryChangeCmd cmd)
    {
        // 库区盘点冻结：冻结期间除盘点盈亏调整外，禁止一切库存变动（设计文档 6.8）
        if (!isCheckAdjust(cmd.getBizType()))
        {
            com.ruoyi.biz.domain.entity.BizWarehouseArea area = areaMapper.selectById(cmd.getAreaId());
            if (area != null && "Y".equals(area.getFrozen()))
            {
                throw new ServiceException("库区 " + area.getName() + " 盘点冻结中，暂不可进行库存变动",
                    BizErrorCode.STOCK_FROZEN);
            }
        }
        String batchNo = cmd.getBatchNo() == null ? BizConstants.DEFAULT_BATCH_NO : cmd.getBatchNo();
        BigDecimal qtyDelta = cmd.getQtyDelta() == null ? BigDecimal.ZERO : cmd.getQtyDelta();
        BigDecimal lockDelta = cmd.getLockDelta() == null ? BigDecimal.ZERO : cmd.getLockDelta();
        BigDecimal unitCost = cmd.getUnitCost() == null ? BigDecimal.ZERO : cmd.getUnitCost();

        BizInventory inv = inventoryMapper.selectForUpdate(cmd.getProductId(), cmd.getAreaId(), batchNo);
        if (inv == null)
        {
            try
            {
                inventoryMapper.insertInitialRow(cmd.getProductId(), cmd.getAreaId(), batchNo);
            }
            catch (DuplicateKeyException ignored)
            {
                // 并发初始化冲突，重新行锁读取
            }
            inv = inventoryMapper.selectForUpdate(cmd.getProductId(), cmd.getAreaId(), batchNo);
        }
        if (inv == null)
        {
            throw new ServiceException("库存行初始化失败", BizErrorCode.STOCK_NOT_ENOUGH);
        }

        BigDecimal before = inv.getQty();
        BigDecimal after = before.add(qtyDelta);
        BigDecimal newLock = inv.getLockQty().add(lockDelta);
        if (after.signum() < 0 || newLock.compareTo(after) > 0)
        {
            throw new ServiceException("可用库存不足或锁定量超过实物库存", BizErrorCode.STOCK_NOT_ENOUGH);
        }

        // 移动加权平均成本：仅实物入库（qtyDelta > 0）时重算
        BigDecimal newAvgCost = inv.getAvgCost();
        if (qtyDelta.signum() > 0)
        {
            BigDecimal oldValue = before.multiply(inv.getAvgCost());
            BigDecimal newValue = qtyDelta.multiply(unitCost);
            newAvgCost = after.signum() > 0
                ? oldValue.add(newValue).divide(after, UnitConvertUtil.COST_SCALE, RoundingMode.HALF_UP)
                : unitCost.setScale(UnitConvertUtil.COST_SCALE, RoundingMode.HALF_UP);
        }

        int updated = inventoryMapper.updateQtyAndLock(inv.getId(), after, newLock, newAvgCost, inv.getVersion());
        if (updated == 0)
        {
            throw new ServiceException("库存并发更新冲突，请重试", BizErrorCode.CONCURRENT_CONFLICT);
        }

        BizInventoryFlow flow = new BizInventoryFlow();
        flow.setBizType(cmd.getBizType());
        flow.setBizNo(cmd.getBizNo());
        flow.setProductId(cmd.getProductId());
        flow.setAreaId(cmd.getAreaId());
        flow.setBatchNo(batchNo);
        flow.setBeforeQty(before);
        flow.setChangeQty(qtyDelta);
        flow.setAfterQty(after);
        flow.setLockChange(lockDelta);
        flow.setUnitCost(unitCost);
        flow.setAmount(cmd.getAmount() == null ? BigDecimal.ZERO : cmd.getAmount());
        flow.setOperatorId(cmd.getOperatorId());
        flow.setCreateTime(new Date());
        flowMapper.insert(flow);
    }
}
