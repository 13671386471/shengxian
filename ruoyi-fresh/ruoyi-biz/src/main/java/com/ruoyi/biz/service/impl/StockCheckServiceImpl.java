package com.ruoyi.biz.service.impl;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.biz.annotation.Idempotent;
import com.ruoyi.biz.constant.BillPrefix;
import com.ruoyi.biz.constant.BizConstants;
import com.ruoyi.biz.constant.BizErrorCode;
import com.ruoyi.biz.domain.bo.BizInventoryChangeCmd;
import com.ruoyi.biz.domain.bo.CheckScanItemCmd;
import com.ruoyi.biz.domain.bo.CheckScanSubmitCmd;
import com.ruoyi.biz.domain.bo.StockCheckCreateCmd;
import com.ruoyi.biz.domain.entity.BizInventory;
import com.ruoyi.biz.domain.entity.BizOperationLog;
import com.ruoyi.biz.domain.entity.BizStockCheck;
import com.ruoyi.biz.domain.entity.BizStockCheckItem;
import com.ruoyi.biz.domain.entity.BizWarehouseArea;
import com.ruoyi.biz.enums.InventoryBizType;
import com.ruoyi.biz.mapper.BizIdempotentMapper;
import com.ruoyi.biz.mapper.BizInventoryMapper;
import com.ruoyi.biz.mapper.BizOperationLogMapper;
import com.ruoyi.biz.mapper.BizStockCheckItemMapper;
import com.ruoyi.biz.mapper.BizStockCheckMapper;
import com.ruoyi.biz.mapper.BizWarehouseAreaMapper;
import com.ruoyi.biz.service.BaseBizService;
import com.ruoyi.biz.service.InventoryService;
import com.ruoyi.biz.service.StockCheckService;
import com.ruoyi.biz.util.BillNoUtil;
import com.ruoyi.biz.util.UnitConvertUtil;
import com.ruoyi.common.exception.ServiceException;
/**
 * 盘点（设计文档 6.8，阶段 4 / F-17、F-18）
 * 创建时生成账面快照并冻结涉及库区；扫码累加实盘数；提交时盘盈/盘亏分别走 InventoryService.change。
 */
@Service
public class StockCheckServiceImpl extends BaseBizService implements StockCheckService {
    @Autowired private BizStockCheckMapper checkMapper;
    @Autowired private BizStockCheckItemMapper itemMapper;
    @Autowired private BizInventoryMapper inventoryMapper;
    @Autowired private BizWarehouseAreaMapper areaMapper;
    @Autowired private BizIdempotentMapper idempotentMapper;
    @Autowired private BizOperationLogMapper logMapper;
    @Autowired private BillNoUtil billNoUtil;
    @Autowired private InventoryService inventoryService;

    @Override
    @Idempotent(bizType = "CHECK")
    @Transactional(rollbackFor = Exception.class)
    public BizStockCheck create(StockCheckCreateCmd cmd) {
        if (cmd==null || cmd.getAreaIds()==null || cmd.getAreaIds().isEmpty())
            throw new ServiceException("请选择盘点库区", BizErrorCode.PARAM_INVALID);
        String username = currentUsername();
        List<BizWarehouseArea> areas = new ArrayList<>();
        for (Long id : cmd.getAreaIds()) {
            BizWarehouseArea a = areaMapper.selectById(id);
            if (a==null || !BizConstants.STATUS_NORMAL.equals(a.getStatus())) throw new ServiceException("盘点库区不存在或已停用", BizErrorCode.PARAM_INVALID);
            if ("Y".equals(a.getFrozen())) throw new ServiceException("库区 " + a.getName() + " 正在盘点中，不可重复创建", BizErrorCode.STOCK_FROZEN);
            areas.add(a);
        }
        String checkNo = billNoUtil.next(BillPrefix.PD);
        BizStockCheck check = new BizStockCheck();
        check.setCheckNo(checkNo); check.setParentCheckId(cmd.getParentCheckId());
        check.setIsRecheck(cmd.getParentCheckId()==null ? "N" : "Y"); check.setStatus("CHECKING");
        check.setCheckUserId(currentUserId()); check.setRemark(cmd.getRemark());
        check.setCreateBy(username); check.setUpdateBy(username);
        checkMapper.insert(check);

        // 账面数量快照：仅当前库存行，扫码遇到新商品时再补 book_qty=0 明细
        List<BizInventory> rows = inventoryMapper.selectList(cmd.getProductId(), null);
        List<BizStockCheckItem> items = new ArrayList<>();
        for (BizInventory inv : rows) {
            if (!cmd.getAreaIds().contains(inv.getAreaId())) continue;
            BizStockCheckItem it = new BizStockCheckItem();
            it.setCheckId(check.getId()); it.setProductId(inv.getProductId()); it.setAreaId(inv.getAreaId());
            it.setBookQty(nz(inv.getQty())); it.setActualQty(BigDecimal.ZERO);
            it.setGainQty(BigDecimal.ZERO); it.setLossQty(BigDecimal.ZERO);
            it.setCreateBy(username); it.setUpdateBy(username);
            items.add(it);
        }
        if (!items.isEmpty()) itemMapper.insertBatch(items);
        for (BizWarehouseArea a : areas) areaMapper.updateFrozen(a.getId(), "Y", username);
        idempotentMapper.updateBizNo(cmd.getRequestNo(), checkNo);
        writeLog(checkNo, "CREATE", "创建盘点任务，账面快照 " + items.size() + " 行，冻结库区 " + areas.size() + " 个");
        return check;
    }

    @Override
    @Idempotent(bizType = "SCAN_CHECK")
    @Transactional(rollbackFor = Exception.class)
    public int submitScan(CheckScanSubmitCmd cmd) {
        if (cmd==null || cmd.getCheckId()==null || cmd.getItems()==null || cmd.getItems().isEmpty())
            throw new ServiceException("盘点单与扫码明细不能为空", BizErrorCode.PARAM_INVALID);
        BizStockCheck check = checkMapper.selectById(cmd.getCheckId());
        if (check==null || !"CHECKING".equals(check.getStatus())) throw new ServiceException("盘点单不存在或已提交", BizErrorCode.STATUS_ILLEGAL);
        String username = currentUsername();
        int count = 0;
        for (CheckScanItemCmd one : cmd.getItems()) {
            if (one==null || one.getProductId()==null || one.getAreaId()==null || one.getQty()==null || one.getQty().signum()<=0)
                throw new ServiceException("扫码明细不完整", BizErrorCode.PARAM_INVALID);
            BizStockCheckItem it = itemMapper.selectByCheckAndProduct(check.getId(), one.getProductId(), one.getAreaId());
            if (it==null) {
                it = new BizStockCheckItem();
                it.setCheckId(check.getId()); it.setProductId(one.getProductId()); it.setAreaId(one.getAreaId());
                it.setBookQty(BigDecimal.ZERO); it.setActualQty(BigDecimal.ZERO);
                it.setGainQty(BigDecimal.ZERO); it.setLossQty(BigDecimal.ZERO);
                it.setCreateBy(username); it.setUpdateBy(username);
                itemMapper.insert(it);
                it = itemMapper.selectByCheckAndProduct(check.getId(), one.getProductId(), one.getAreaId());
            }
            BigDecimal delta = one.getQty().setScale(UnitConvertUtil.QTY_SCALE, RoundingMode.HALF_UP);
            itemMapper.addActual(it.getId(), delta, username);
            count++;
        }
        idempotentMapper.updateBizNo(cmd.getRequestNo(), check.getCheckNo());
        return count;
    }

    @Override
    @Idempotent(bizType = "CHECK_SUBMIT")
    @Transactional(rollbackFor = Exception.class)
    public BizStockCheck submit(Long checkId, String requestNo) {
        BizStockCheck check = checkMapper.selectById(checkId);
        if (check==null) throw new ServiceException("盘点单不存在", BizErrorCode.PARAM_INVALID);
        if (!"CHECKING".equals(check.getStatus())) throw new ServiceException("盘点单当前状态不允许提交", BizErrorCode.STATUS_ILLEGAL);
        List<BizStockCheckItem> items = itemMapper.selectByCheckId(checkId);
        String username = currentUsername();
        Set<Long> areaIds = new HashSet<>();
        for (BizStockCheckItem it : items) {
            areaIds.add(it.getAreaId());
            BigDecimal book = nz(it.getBookQty()), actual = nz(it.getActualQty());
            BigDecimal gain = actual.subtract(book).signum()>0 ? actual.subtract(book) : BigDecimal.ZERO;
            BigDecimal loss = book.subtract(actual).signum()>0 ? book.subtract(actual) : BigDecimal.ZERO;
            itemMapper.updateResult(it.getId(), actual, gain, loss, username);
            BizInventory inv = inventoryMapper.selectByProductArea(it.getProductId(), it.getAreaId(), BizConstants.DEFAULT_BATCH_NO);
            BigDecimal unitCost = inv==null ? BigDecimal.ZERO : nz(inv.getAvgCost());
            if (gain.signum()>0) change(InventoryBizType.CHECK_GAIN, check.getCheckNo(), it.getProductId(), it.getAreaId(), gain, unitCost);
            if (loss.signum()>0) change(InventoryBizType.CHECK_LOSS, check.getCheckNo(), it.getProductId(), it.getAreaId(), loss.negate(), unitCost);
        }
        check.setStatus("DONE"); check.setSubmitTime(new Date()); check.setUpdateBy(username);
        checkMapper.updateStatus(check);
        for (Long areaId : areaIds) areaMapper.updateFrozen(areaId, "N", username);
        idempotentMapper.updateBizNo(requestNo, check.getCheckNo());
        writeLog(check.getCheckNo(), "SUBMIT", "提交盘点，明细 " + items.size() + " 行，盈亏已调整库存并解冻库区");
        return check;
    }

    @Override
    @Idempotent(bizType = "CHECK_RECHECK")
    @Transactional(rollbackFor = Exception.class)
    public BizStockCheck recheck(Long parentCheckId, String requestNo) {
        BizStockCheck parent = checkMapper.selectById(parentCheckId);
        if (parent==null) throw new ServiceException("原盘点单不存在", BizErrorCode.PARAM_INVALID);
        if (!"DONE".equals(parent.getStatus())) throw new ServiceException("仅已提交盘点单可发起复盘", BizErrorCode.STATUS_ILLEGAL);
        List<BizStockCheckItem> items = itemMapper.selectByCheckId(parentCheckId);
        Set<Long> areaIds = new HashSet<>();
        for (BizStockCheckItem it : items) areaIds.add(it.getAreaId());
        StockCheckCreateCmd cmd = new StockCheckCreateCmd();
        cmd.setRequestNo(requestNo); cmd.setAreaIds(new ArrayList<>(areaIds)); cmd.setParentCheckId(parentCheckId);
        cmd.setRemark("复盘：" + parent.getCheckNo());
        // 内部调用绕过 AOP，由本方法的 @Idempotent 保证幂等
        BizStockCheck created = doCreate(cmd);
        idempotentMapper.updateBizNo(requestNo, created.getCheckNo());
        return created;
    }

    private BizStockCheck doCreate(StockCheckCreateCmd cmd) { return createInternal(cmd); }

    /** create 的实际逻辑（create / recheck 共用） */
    private BizStockCheck createInternal(StockCheckCreateCmd cmd) {
        String username = currentUsername();
        List<BizWarehouseArea> areas = new ArrayList<>();
        for (Long id : cmd.getAreaIds()) {
            BizWarehouseArea a = areaMapper.selectById(id);
            if (a==null || !BizConstants.STATUS_NORMAL.equals(a.getStatus())) throw new ServiceException("盘点库区不存在或已停用", BizErrorCode.PARAM_INVALID);
            if ("Y".equals(a.getFrozen())) throw new ServiceException("库区 " + a.getName() + " 正在盘点中", BizErrorCode.STOCK_FROZEN);
            areas.add(a);
        }
        String checkNo = billNoUtil.next(BillPrefix.PD);
        BizStockCheck check = new BizStockCheck();
        check.setCheckNo(checkNo); check.setParentCheckId(cmd.getParentCheckId());
        check.setIsRecheck(cmd.getParentCheckId()==null ? "N" : "Y"); check.setStatus("CHECKING");
        check.setCheckUserId(currentUserId()); check.setRemark(cmd.getRemark());
        check.setCreateBy(username); check.setUpdateBy(username);
        checkMapper.insert(check);
        List<BizInventory> rows = inventoryMapper.selectList(cmd.getProductId(), null);
        List<BizStockCheckItem> items = new ArrayList<>();
        for (BizInventory inv : rows) {
            if (!cmd.getAreaIds().contains(inv.getAreaId())) continue;
            BizStockCheckItem it = new BizStockCheckItem();
            it.setCheckId(check.getId()); it.setProductId(inv.getProductId()); it.setAreaId(inv.getAreaId());
            it.setBookQty(nz(inv.getQty())); it.setActualQty(BigDecimal.ZERO);
            it.setGainQty(BigDecimal.ZERO); it.setLossQty(BigDecimal.ZERO);
            it.setCreateBy(username); it.setUpdateBy(username);
            items.add(it);
        }
        if (!items.isEmpty()) itemMapper.insertBatch(items);
        for (BizWarehouseArea a : areas) areaMapper.updateFrozen(a.getId(), "Y", username);
        writeLog(checkNo, "RECHECK", "复盘单，父单 " + cmd.getParentCheckId() + "，快照 " + items.size() + " 行");
        return check;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long checkId, String requestNo) {
        BizStockCheck check = checkMapper.selectById(checkId);
        if (check==null || !"CHECKING".equals(check.getStatus())) throw new ServiceException("盘点单不存在或不可取消", BizErrorCode.STATUS_ILLEGAL);
        List<BizStockCheckItem> items = itemMapper.selectByCheckId(checkId);
        Set<Long> areaIds = new HashSet<>();
        for (BizStockCheckItem it : items) areaIds.add(it.getAreaId());
        check.setStatus("CANCELLED"); check.setUpdateBy(currentUsername());
        checkMapper.updateStatus(check);
        for (Long areaId : areaIds) areaMapper.updateFrozen(areaId, "N", currentUsername());
        writeLog(check.getCheckNo(), "CANCEL", "取消盘点并解冻库区");
    }

    private void change(InventoryBizType type, String no, Long productId, Long areaId, BigDecimal delta, BigDecimal unitCost) {
        BizInventoryChangeCmd c = new BizInventoryChangeCmd();
        c.setBizType(type.code()); c.setBizNo(no); c.setProductId(productId); c.setAreaId(areaId);
        c.setQtyDelta(delta); c.setUnitCost(unitCost);
        c.setAmount(UnitConvertUtil.calcAmount(delta.abs(), unitCost)); c.setOperatorId(currentUserId());
        inventoryService.change(c);
    }
    private void writeLog(String no, String action, String detail) {
        BizOperationLog l = new BizOperationLog(); l.setOperatorId(currentUserId());
        l.setBizType("CHECK"); l.setBizNo(no); l.setAction(action); l.setDetail(detail); logMapper.insert(l);
    }
    @Override public BizStockCheck selectById(Long id) { BizStockCheck c=checkMapper.selectById(id); if(c!=null)c.setItems(itemMapper.selectByCheckId(id)); return c; }
    @Override public List<BizStockCheck> selectList(BizStockCheck q) { return checkMapper.selectList(q); }
    @Override public List<BizStockCheck> selectChecking() { return checkMapper.selectChecking(); }
    @Override public List<BizStockCheckItem> selectItems(Long checkId) { return itemMapper.selectByCheckId(checkId); }
    private BigDecimal nz(BigDecimal v) { return v==null?BigDecimal.ZERO:v; }
}
