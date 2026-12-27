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
import com.ruoyi.biz.constant.BizErrorCode;
import com.ruoyi.biz.domain.bo.PaymentReceiveCmd;
import com.ruoyi.biz.domain.entity.BizOperationLog;
import com.ruoyi.biz.domain.entity.BizPaymentRecord;
import com.ruoyi.biz.domain.entity.BizSalesOrder;
import com.ruoyi.biz.enums.SalesOrderStatus;
import com.ruoyi.biz.enums.SettlementStatus;
import com.ruoyi.biz.mapper.BizIdempotentMapper;
import com.ruoyi.biz.mapper.BizOperationLogMapper;
import com.ruoyi.biz.mapper.BizPaymentRecordMapper;
import com.ruoyi.biz.mapper.BizSalesOrderMapper;
import com.ruoyi.biz.service.BaseBizService;
import com.ruoyi.biz.service.PaymentService;
import com.ruoyi.biz.util.BillNoUtil;
import com.ruoyi.common.exception.ServiceException;

/** 收款核销与欠款派生（设计文档 6.7，阶段 3 / WBS B6） */
@Service
public class PaymentServiceImpl extends BaseBizService implements PaymentService
{
    @Autowired private BizPaymentRecordMapper paymentMapper;
    @Autowired private BizSalesOrderMapper orderMapper;
    @Autowired private BizIdempotentMapper idempotentMapper;
    @Autowired private BizOperationLogMapper logMapper;
    @Autowired private BillNoUtil billNoUtil;

    @Override
    @Idempotent(bizType = "PAYMENT")
    @Transactional(rollbackFor = Exception.class)
    public BizPaymentRecord receive(PaymentReceiveCmd cmd)
    {
        if (cmd == null || cmd.getSalesId() == null || cmd.getAmount() == null
            || cmd.getAmount().signum() <= 0)
        {
            throw new ServiceException("订单与收款金额不能为空且金额须大于 0", BizErrorCode.PARAM_INVALID);
        }
        BizSalesOrder order = orderMapper.selectForUpdate(cmd.getSalesId());
        if (order == null) { throw new ServiceException("销售订单不存在", BizErrorCode.PARAM_INVALID); }
        if (!SalesOrderStatus.DELIVERED.contains(order.getStatus()))
        {
            throw new ServiceException("订单未发货，不允许登记收款（" + order.getStatus() + "）",
                BizErrorCode.STATUS_ILLEGAL);
        }
        BigDecimal amount = cmd.getAmount().setScale(2, RoundingMode.HALF_UP);
        BigDecimal receivable = nz(order.getReceivableAmount());
        BigDecimal paid = nz(paymentMapper.sumBySalesId(order.getId()));
        if (paid.add(amount).compareTo(receivable) > 0)
        {
            throw new ServiceException("收款金额超过应收（剩余 " + receivable.subtract(paid) + "）",
                BizErrorCode.PAYMENT_EXCEED);
        }
        String paymentNo = billNoUtil.next(BillPrefix.SK);
        String username = currentUsername();
        BizPaymentRecord record = new BizPaymentRecord();
        record.setPaymentNo(paymentNo);
        record.setRequestNo(cmd.getRequestNo());
        record.setCustomerId(order.getCustomerId());
        record.setSalesId(order.getId());
        record.setAmount(amount);
        record.setPayMethod(cmd.getPayMethod());
        record.setPayTime(cmd.getPayTime() == null ? new Date() : cmd.getPayTime());
        record.setOperatorId(currentUserId());
        record.setRemark(cmd.getRemark());
        record.setCreateBy(username);
        record.setUpdateBy(username);
        paymentMapper.insert(record);

        BigDecimal newPaid = paid.add(amount);
        order.setSettlementStatus(SettlementStatus.of(receivable, newPaid).name());
        order.setUpdateBy(username);
        orderMapper.updateSettlement(order);

        idempotentMapper.updateBizNo(cmd.getRequestNo(), paymentNo);
        BizOperationLog log = new BizOperationLog();
        log.setOperatorId(currentUserId());
        log.setBizType("PAYMENT");
        log.setBizNo(paymentNo);
        log.setAction("CREATE");
        log.setDetail("订单 " + order.getOrderNo() + " 收款 " + amount + "，累计收款 " + newPaid
            + "，未结 " + receivable.subtract(newPaid));
        logMapper.insert(log);
        return record;
    }

    @Override
    public List<BizPaymentRecord> selectList(BizPaymentRecord query)
    {
        return paymentMapper.selectList(query);
    }

    private BigDecimal nz(BigDecimal v) { return v == null ? BigDecimal.ZERO : v; }
}
