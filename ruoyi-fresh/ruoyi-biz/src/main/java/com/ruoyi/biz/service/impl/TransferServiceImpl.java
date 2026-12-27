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
import com.ruoyi.biz.domain.bo.TransferCmd;
import com.ruoyi.biz.domain.entity.BizInventory;
import com.ruoyi.biz.domain.entity.BizOperationLog;
import com.ruoyi.biz.domain.entity.BizProduct;
import com.ruoyi.biz.domain.entity.BizTransfer;
import com.ruoyi.biz.domain.entity.BizWarehouseArea;
import com.ruoyi.biz.enums.InventoryBizType;
import com.ruoyi.biz.mapper.BizIdempotentMapper;
import com.ruoyi.biz.mapper.BizInventoryMapper;
import com.ruoyi.biz.mapper.BizOperationLogMapper;
import com.ruoyi.biz.mapper.BizProductMapper;
import com.ruoyi.biz.mapper.BizTransferMapper;
import com.ruoyi.biz.mapper.BizWarehouseAreaMapper;
import com.ruoyi.biz.service.BaseBizService;
import com.ruoyi.biz.service.InventoryService;
import com.ruoyi.biz.service.TransferService;
import com.ruoyi.biz.util.BillNoUtil;
import com.ruoyi.biz.util.UnitConvertUtil;
import com.ruoyi.common.exception.ServiceException;
/** 库区间调拨（设计文档 5.3/6.4，阶段 4 / F-16）：同事务双库区变动 + 双流水，创建即 DONE */
@Service
public class TransferServiceImpl extends BaseBizService implements TransferService {
    @Autowired private BizTransferMapper transferMapper;
    @Autowired private BizProductMapper productMapper;
    @Autowired private BizWarehouseAreaMapper areaMapper;
    @Autowired private BizInventoryMapper inventoryMapper;
    @Autowired private BizIdempotentMapper idempotentMapper;
    @Autowired private BizOperationLogMapper logMapper;
    @Autowired private BillNoUtil billNoUtil;
    @Autowired private InventoryService inventoryService;

    @Override
    @Idempotent(bizType = "TRANSFER")
    @Transactional(rollbackFor = Exception.class)
    public BizTransfer submit(TransferCmd cmd) {
        if (cmd==null || cmd.getProductId()==null || cmd.getFromAreaId()==null
            || cmd.getToAreaId()==null || cmd.getQty()==null || cmd.getQty().signum()<=0) {
            throw new ServiceException("商品/调出/调入库区/数量不能为空且数量须大于 0", BizErrorCode.PARAM_INVALID);
        }
        if (cmd.getFromAreaId().equals(cmd.getToAreaId())) throw new ServiceException("调出与调入库区不能相同", BizErrorCode.PARAM_INVALID);
        BizProduct product = productMapper.selectById(cmd.getProductId());
        BizWarehouseArea from = areaMapper.selectById(cmd.getFromAreaId());
        BizWarehouseArea to = areaMapper.selectById(cmd.getToAreaId());
        if (product==null || !BizConstants.STATUS_NORMAL.equals(product.getStatus())) throw new ServiceException("商品不存在或已停用", BizErrorCode.PARAM_INVALID);
        if (from==null || to==null || !BizConstants.STATUS_NORMAL.equals(from.getStatus()) || !BizConstants.STATUS_NORMAL.equals(to.getStatus())) throw new ServiceException("库区不存在或已停用", BizErrorCode.PARAM_INVALID);
        BigDecimal qty = cmd.getQty().setScale(UnitConvertUtil.QTY_SCALE, RoundingMode.HALF_UP);
        BizInventory inv = inventoryMapper.selectByProductArea(product.getId(), from.getId(), BizConstants.DEFAULT_BATCH_NO);
        BigDecimal available = inv==null ? BigDecimal.ZERO : nz(inv.getQty()).subtract(nz(inv.getLockQty()));
        if (available.compareTo(qty)<0) throw new ServiceException("调出库区可用库存不足", BizErrorCode.STOCK_NOT_ENOUGH);
        BigDecimal unitCost = inv==null ? BigDecimal.ZERO : nz(inv.getAvgCost());
        String transferNo = billNoUtil.next(BillPrefix.DB);
        String username = currentUsername();
        BizTransfer t = new BizTransfer();
        t.setTransferNo(transferNo); t.setProductId(product.getId()); t.setFromAreaId(from.getId());
        t.setToAreaId(to.getId()); t.setQty(qty); t.setStatus("DONE"); t.setOperatorId(currentUserId());
        t.setRemark(cmd.getRemark()); t.setCreateBy(username); t.setUpdateBy(username);
        transferMapper.insert(t);
        change(InventoryBizType.TRANSFER_OUT, transferNo, product.getId(), from.getId(), qty.negate(), unitCost);
        change(InventoryBizType.TRANSFER_IN, transferNo, product.getId(), to.getId(), qty, unitCost);
        idempotentMapper.updateBizNo(cmd.getRequestNo(), transferNo);
        BizOperationLog l = new BizOperationLog(); l.setOperatorId(currentUserId());
        l.setBizType("TRANSFER"); l.setBizNo(transferNo); l.setAction("SUBMIT");
        l.setDetail("调拨 " + qty + "：" + from.getName() + " -> " + to.getName()); logMapper.insert(l);
        return t;
    }
    private void change(InventoryBizType type, String no, Long productId, Long areaId, BigDecimal delta, BigDecimal unitCost) {
        BizInventoryChangeCmd c = new BizInventoryChangeCmd();
        c.setBizType(type.code()); c.setBizNo(no); c.setProductId(productId); c.setAreaId(areaId);
        c.setQtyDelta(delta); c.setUnitCost(unitCost);
        c.setAmount(UnitConvertUtil.calcAmount(delta.abs(), unitCost)); c.setOperatorId(currentUserId());
        inventoryService.change(c);
    }
    @Override public BizTransfer selectById(Long id) { return transferMapper.selectById(id); }
    @Override public List<BizTransfer> selectList(BizTransfer q) { return transferMapper.selectList(q); }
    private BigDecimal nz(BigDecimal v) { return v==null?BigDecimal.ZERO:v; }
}
