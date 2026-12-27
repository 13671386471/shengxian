package com.ruoyi.biz.service.impl;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.biz.annotation.Idempotent;
import com.ruoyi.biz.constant.BillPrefix;
import com.ruoyi.biz.constant.BizConstants;
import com.ruoyi.biz.constant.BizErrorCode;
import com.ruoyi.biz.domain.bo.BizInventoryChangeCmd;
import com.ruoyi.biz.domain.bo.StockLossCmd;
import com.ruoyi.biz.domain.entity.BizInventory;
import com.ruoyi.biz.domain.entity.BizOperationLog;
import com.ruoyi.biz.domain.entity.BizProduct;
import com.ruoyi.biz.domain.entity.BizStockLoss;
import com.ruoyi.biz.domain.entity.BizWarehouseArea;
import com.ruoyi.biz.enums.InventoryBizType;
import com.ruoyi.biz.mapper.BizIdempotentMapper;
import com.ruoyi.biz.mapper.BizInventoryMapper;
import com.ruoyi.biz.mapper.BizOperationLogMapper;
import com.ruoyi.biz.mapper.BizProductMapper;
import com.ruoyi.biz.mapper.BizStockLossMapper;
import com.ruoyi.biz.mapper.BizWarehouseAreaMapper;
import com.ruoyi.biz.service.BaseBizService;
import com.ruoyi.biz.service.InventoryService;
import com.ruoyi.biz.service.StockLossService;
import com.ruoyi.biz.util.BillNoUtil;
import com.ruoyi.biz.util.UnitConvertUtil;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;
/** 报损（设计文档 6.4/6.8，阶段 4 / F-16）：唯一入口 InventoryService.change(LOSS) */
@Service
public class StockLossServiceImpl extends BaseBizService implements StockLossService {
    @Autowired private BizStockLossMapper lossMapper;
    @Autowired private BizProductMapper productMapper;
    @Autowired private BizWarehouseAreaMapper areaMapper;
    @Autowired private BizInventoryMapper inventoryMapper;
    @Autowired private BizIdempotentMapper idempotentMapper;
    @Autowired private BizOperationLogMapper logMapper;
    @Autowired private BillNoUtil billNoUtil;
    @Autowired private InventoryService inventoryService;

    @Override
    @Idempotent(bizType = "STOCK_LOSS")
    @Transactional(rollbackFor = Exception.class)
    public BizStockLoss submit(StockLossCmd cmd) {
        if (cmd == null || cmd.getProductId()==null || cmd.getAreaId()==null || cmd.getLossQty()==null
            || cmd.getLossQty().signum() <= 0 || StringUtils.isEmpty(cmd.getLossReason())) {
            throw new ServiceException("商品/库区/报损数量/报损原因不能为空且数量须大于 0", BizErrorCode.PARAM_INVALID);
        }
        BizProduct product = productMapper.selectById(cmd.getProductId());
        BizWarehouseArea area = areaMapper.selectById(cmd.getAreaId());
        if (product == null || !BizConstants.STATUS_NORMAL.equals(product.getStatus())) throw new ServiceException("商品不存在或已停用", BizErrorCode.PARAM_INVALID);
        if (area == null || !BizConstants.STATUS_NORMAL.equals(area.getStatus())) throw new ServiceException("库区不存在或已停用", BizErrorCode.PARAM_INVALID);
        BigDecimal qty = cmd.getLossQty().setScale(UnitConvertUtil.QTY_SCALE, RoundingMode.HALF_UP);
        BizInventory inv = inventoryMapper.selectByProductArea(product.getId(), area.getId(), BizConstants.DEFAULT_BATCH_NO);
        BigDecimal available = inv==null ? BigDecimal.ZERO : nz(inv.getQty()).subtract(nz(inv.getLockQty()));
        if (available.compareTo(qty) < 0) throw new ServiceException("可用库存不足，无法报损（可用 " + available + "）", BizErrorCode.STOCK_NOT_ENOUGH);
        BigDecimal unitCost = inv==null ? BigDecimal.ZERO : nz(inv.getAvgCost());
        String lossNo = billNoUtil.next(BillPrefix.BS);
        String username = currentUsername();
        BizStockLoss loss = new BizStockLoss();
        loss.setLossNo(lossNo); loss.setProductId(product.getId()); loss.setAreaId(area.getId());
        loss.setLossQty(qty); loss.setLossReason(cmd.getLossReason());
        loss.setLossStage(StringUtils.isEmpty(cmd.getLossStage()) ? "STOCK_LOSS" : cmd.getLossStage());
        loss.setOperatorId(currentUserId()); loss.setRemark(cmd.getRemark());
        loss.setCreateBy(username); loss.setUpdateBy(username);
        lossMapper.insert(loss);

        BizInventoryChangeCmd c = new BizInventoryChangeCmd();
        c.setBizType(InventoryBizType.LOSS.code()); c.setBizNo(lossNo);
        c.setProductId(product.getId()); c.setAreaId(area.getId());
        c.setQtyDelta(qty.negate()); c.setUnitCost(unitCost);
        c.setAmount(UnitConvertUtil.calcAmount(qty, unitCost)); c.setOperatorId(currentUserId());
        inventoryService.change(c);
        idempotentMapper.updateBizNo(cmd.getRequestNo(), lossNo);
        writeLog(lossNo, "SUBMIT", "报损 " + qty + "，原因 " + cmd.getLossReason());
        return loss;
    }
    private void writeLog(String no, String action, String detail) {
        BizOperationLog l = new BizOperationLog(); l.setOperatorId(currentUserId());
        l.setBizType("STOCK_LOSS"); l.setBizNo(no); l.setAction(action); l.setDetail(detail); logMapper.insert(l);
    }
    @Override public BizStockLoss selectById(Long id) { return lossMapper.selectById(id); }
    @Override public List<BizStockLoss> selectList(BizStockLoss q) { return lossMapper.selectList(q); }
    private BigDecimal nz(BigDecimal v) { return v==null?BigDecimal.ZERO:v; }
}
