package com.ruoyi.biz.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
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
import com.ruoyi.biz.domain.bo.BizInventoryChangeCmd;
import com.ruoyi.biz.domain.bo.SortSubmitCmd;
import com.ruoyi.biz.domain.bo.SortSubmitItemCmd;
import com.ruoyi.biz.domain.bo.SortTaskGenerateCmd;
import com.ruoyi.biz.domain.entity.BizInventory;
import com.ruoyi.biz.domain.entity.BizOperationLog;
import com.ruoyi.biz.domain.entity.BizSalesItem;
import com.ruoyi.biz.domain.entity.BizSalesOrder;
import com.ruoyi.biz.domain.entity.BizSortTask;
import com.ruoyi.biz.domain.entity.BizSortTaskItem;
import com.ruoyi.biz.domain.entity.BizWarehouseArea;
import com.ruoyi.biz.enums.InventoryBizType;
import com.ruoyi.biz.enums.SalesOrderStatus;
import com.ruoyi.biz.mapper.BizIdempotentMapper;
import com.ruoyi.biz.mapper.BizInventoryMapper;
import com.ruoyi.biz.mapper.BizOperationLogMapper;
import com.ruoyi.biz.mapper.BizSalesItemMapper;
import com.ruoyi.biz.mapper.BizSalesOrderMapper;
import com.ruoyi.biz.mapper.BizSortTaskItemMapper;
import com.ruoyi.biz.mapper.BizSortTaskMapper;
import com.ruoyi.biz.mapper.BizWarehouseAreaMapper;
import com.ruoyi.biz.service.BaseBizService;
import com.ruoyi.biz.service.InventoryService;
import com.ruoyi.biz.service.SalesOrderService;
import com.ruoyi.biz.service.SortTaskService;
import com.ruoyi.biz.util.BillNoUtil;
import com.ruoyi.biz.util.UnitConvertUtil;
import com.ruoyi.common.exception.ServiceException;

/**
 * 分拣任务（设计文档 6.6，阶段 3 / WBS B6）
 * 预占只锁锁定量，不扣实物库存；实出录入不改应收；发货确认才扣实物并重算应收。
 */
@Service
public class SortTaskServiceImpl extends BaseBizService implements SortTaskService
{
    @Autowired private BizSortTaskMapper taskMapper;
    @Autowired private BizSortTaskItemMapper taskItemMapper;
    @Autowired private BizSalesOrderMapper orderMapper;
    @Autowired private BizSalesItemMapper itemMapper;
    @Autowired private BizInventoryMapper inventoryMapper;
    @Autowired private BizWarehouseAreaMapper areaMapper;
    @Autowired private BizIdempotentMapper idempotentMapper;
    @Autowired private BizOperationLogMapper logMapper;
    @Autowired private BillNoUtil billNoUtil;
    @Autowired private InventoryService inventoryService;
    @Autowired private SalesOrderService salesOrderService;

    @Override
    @Idempotent(bizType = "SORT_TASK")
    @Transactional(rollbackFor = Exception.class)
    public BizSortTask generate(SortTaskGenerateCmd cmd)
    {
        if (cmd == null || (cmd.getOrderIds() == null || cmd.getOrderIds().isEmpty())
            && (cmd.getDeliveryDate() == null || cmd.getDeliveryDate().isEmpty()))
        {
            throw new ServiceException("须指定订单或配送日期", BizErrorCode.PARAM_INVALID);
        }
        List<BizSalesOrder> orders = new ArrayList<>();
        if (cmd.getOrderIds() != null && !cmd.getOrderIds().isEmpty())
        {
            for (Long id : cmd.getOrderIds())
            {
                BizSalesOrder o = orderMapper.selectForUpdate(id);
                if (o == null) { throw new ServiceException("订单不存在：" + id, BizErrorCode.PARAM_INVALID); }
                orders.add(o);
            }
        }
        else
        {
            orders = orderMapper.selectWaitSort(cmd.getDeliveryDate(), cmd.getDeliveryUserId());
        }
        if (orders.isEmpty()) { throw new ServiceException("没有待分拣的订单", BizErrorCode.PARAM_INVALID); }
        for (BizSalesOrder o : orders)
        {
            if (!SalesOrderStatus.WAIT_SORT.name().equals(o.getStatus()))
            {
                throw new ServiceException("订单 " + o.getOrderNo() + " 当前状态不允许生成分拣任务（"
                    + o.getStatus() + "）", BizErrorCode.STATUS_ILLEGAL);
            }
        }

        String taskNo = billNoUtil.next(BillPrefix.FJ);
        String username = currentUsername();
        Date now = new Date();
        BizSortTask task = new BizSortTask();
        task.setTaskNo(taskNo);
        task.setSortDate(orders.get(0).getDeliveryDate() == null ? now : orders.get(0).getDeliveryDate());
        task.setSortUserId(cmd.getSortUserId() == null ? currentUserId() : cmd.getSortUserId());
        task.setDeliveryUserId(cmd.getDeliveryUserId());
        task.setStatus("CREATED");
        task.setCreateBy(username);
        task.setUpdateBy(username);
        taskMapper.insert(task);

        // 预占：按明细锁定基本单位数量，校验可用量后调用库存统一入口
        for (BizSalesOrder order : orders)
        {
            List<BizSalesItem> items = itemMapper.selectBySalesId(order.getId());
            for (BizSalesItem item : items)
            {
                BigDecimal qty = nz(item.getOrderBaseQty());
                if (qty.signum() <= 0) { continue; }
                Long areaId = pickArea(item.getProductId(), qty);
                BizInventoryChangeCmd lock = new BizInventoryChangeCmd();
                lock.setBizType(InventoryBizType.LOCK.code());
                lock.setBizNo(taskNo);
                lock.setProductId(item.getProductId());
                lock.setAreaId(areaId);
                lock.setLockDelta(qty);
                lock.setOperatorId(currentUserId());
                inventoryService.change(lock);
                itemMapper.updateLock(item.getId(), qty, areaId, username);

                BizSortTaskItem ti = new BizSortTaskItem();
                ti.setTaskId(task.getId());
                ti.setSalesId(order.getId());
                ti.setSalesItemId(item.getId());
                ti.setAreaId(areaId);
                ti.setOrderBaseQty(qty);
                ti.setActualBaseQty(qty);   // 初始理论量，录入实出后覆盖
                ti.setDiffBaseQty(BigDecimal.ZERO.setScale(UnitConvertUtil.QTY_SCALE));
                ti.setCreateBy(username);
                ti.setUpdateBy(username);
                taskItemMapper.insert(ti);
            }
            salesOrderService.assertTransition(order.getStatus(), SalesOrderStatus.SORTING.name());
            order.setStatus(SalesOrderStatus.SORTING.name());
            order.setUpdateBy(username);
            orderMapper.updateStatus(order);
        }
        task.setStatus("SORTING");
        task.setUpdateBy(username);
        taskMapper.updateStatus(task);

        idempotentMapper.updateBizNo(cmd.getRequestNo(), taskNo);
        writeLog(taskNo, "CREATE", "生成分拣任务并预占，关联订单 " + orders.size() + " 单");
        return task;
    }

    /** 库区优先级：id 最小的正常库区（默认库区）→ 可用量满足的最大库区；一期不做跨库区拆分 */
    private Long pickArea(Long productId, BigDecimal need)
    {
        BizWarehouseArea q = new BizWarehouseArea();
        q.setStatus(BizConstants.STATUS_NORMAL);
        List<BizWarehouseArea> areas = areaMapper.selectList(q);
        if (areas == null || areas.isEmpty())
        {
            throw new ServiceException("未配置可用的出库库区", BizErrorCode.PARAM_INVALID);
        }
        areas.sort(java.util.Comparator.comparing(BizWarehouseArea::getId));
        for (BizWarehouseArea area : areas)
        {
            BizInventory inv = inventoryMapper.selectByProductArea(productId, area.getId(), BizConstants.DEFAULT_BATCH_NO);
            BigDecimal available = inv == null ? BigDecimal.ZERO : nz(inv.getQty()).subtract(nz(inv.getLockQty()));
            if (available.compareTo(need) >= 0) { return area.getId(); }
        }
        throw new ServiceException("商品可用库存不足，无法预占（需要 " + need + "）", BizErrorCode.STOCK_NOT_ENOUGH);
    }

    @Override
    @Idempotent(bizType = "SORT_SUBMIT")
    @Transactional(rollbackFor = Exception.class)
    public void submit(Long taskId, SortSubmitCmd cmd)
    {
        if (taskId == null) { throw new ServiceException("任务ID不能为空", BizErrorCode.PARAM_INVALID); }
        BizSortTask task = taskMapper.selectById(taskId);
        if (task == null) { throw new ServiceException("分拣任务不存在", BizErrorCode.PARAM_INVALID); }
        if (!"CREATED".equals(task.getStatus()) && !"SORTING".equals(task.getStatus()))
        {
            throw new ServiceException("分拣任务当前状态不允许提交（" + task.getStatus() + "）",
                BizErrorCode.STATUS_ILLEGAL);
        }
        if (cmd == null || cmd.getItems() == null || cmd.getItems().isEmpty())
        {
            throw new ServiceException("实出数量明细不能为空", BizErrorCode.PARAM_INVALID);
        }
        List<BizSortTaskItem> taskItems = taskItemMapper.selectByTaskId(taskId);
        Map<Long, BizSortTaskItem> bySalesItem = new HashMap<>();
        for (BizSortTaskItem ti : taskItems) { bySalesItem.put(ti.getSalesItemId(), ti); }
        String username = currentUsername();
        Set<Long> affectedOrders = new HashSet<>();
        for (SortSubmitItemCmd one : cmd.getItems())
        {
            if (one == null || one.getSalesItemId() == null || one.getActualQty() == null
                || one.getActualQty().signum() < 0)
            {
                throw new ServiceException("实出数量不能为负且须指定明细", BizErrorCode.PARAM_INVALID);
            }
            BizSortTaskItem ti = bySalesItem.get(one.getSalesItemId());
            if (ti == null) { throw new ServiceException("明细不属于该分拣任务", BizErrorCode.PARAM_INVALID); }
            BizSalesItem item = itemMapper.selectForUpdate(one.getSalesItemId());
            if (item == null) { throw new ServiceException("订单明细不存在", BizErrorCode.PARAM_INVALID); }
            BigDecimal actualQty = one.getActualQty().setScale(UnitConvertUtil.QTY_SCALE, RoundingMode.HALF_UP);
            BigDecimal actualBaseQty = UnitConvertUtil.toBaseQty(actualQty, nz(item.getConvertRate()).signum() > 0
                ? item.getConvertRate() : BigDecimal.ONE);
            BigDecimal diff = actualBaseQty.subtract(nz(ti.getOrderBaseQty()));
            taskItemMapper.updateActual(ti.getId(), actualBaseQty, diff, username);
            // 仅记录实出数量，不改应收、不扣实物（设计文档 6.6）
            itemMapper.updateActual(item.getId(), actualQty, actualBaseQty, nz(item.getLineAmount()), username);
            affectedOrders.add(ti.getSalesId());
        }
        task.setStatus("DONE");
        task.setSortTime(new Date());
        task.setUpdateBy(username);
        taskMapper.updateStatus(task);
        for (Long salesId : affectedOrders)
        {
            BizSalesOrder order = orderMapper.selectForUpdate(salesId);
            if (order != null && SalesOrderStatus.SORTING.name().equals(order.getStatus()))
            {
                salesOrderService.assertTransition(order.getStatus(), SalesOrderStatus.WAIT_DELIVERY.name());
                order.setStatus(SalesOrderStatus.WAIT_DELIVERY.name());
                order.setUpdateBy(username);
                orderMapper.updateStatus(order);
            }
        }
        idempotentMapper.updateBizNo(cmd.getRequestNo(), task.getTaskNo());
        writeLog(task.getTaskNo(), "SUBMIT", "录入实出数量，涉及订单 " + affectedOrders.size() + " 单");
    }

    @Override
    public List<BizSortTask> selectList(BizSortTask query) { return taskMapper.selectList(query); }

    @Override
    public BizSortTask selectById(Long id)
    {
        BizSortTask task = taskMapper.selectById(id);
        if (task != null) { task.setItems(taskItemMapper.selectByTaskId(id)); }
        return task;
    }

    @Override
    public List<BizSortTask> selectByUser(Long sortUserId) { return taskMapper.selectByUser(sortUserId); }

    @Override
    public List<BizSortTaskItem> selectItems(Long taskId) { return taskItemMapper.selectByTaskId(taskId); }

    private void writeLog(String bizNo, String action, String detail)
    {
        BizOperationLog log = new BizOperationLog();
        log.setOperatorId(currentUserId());
        log.setBizType("SORT");
        log.setBizNo(bizNo);
        log.setAction(action);
        log.setDetail(detail);
        logMapper.insert(log);
    }

    private BigDecimal nz(BigDecimal v) { return v == null ? BigDecimal.ZERO : v; }
}
