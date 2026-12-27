package com.ruoyi.biz.service;

import java.util.List;
import com.ruoyi.biz.domain.bo.PaymentReceiveCmd;
import com.ruoyi.biz.domain.entity.BizPaymentRecord;

/** 收款核销与欠款派生（阶段 3 / WBS B6） */
public interface PaymentService
{
    /** 幂等 PAYMENT；欠款 = 应收 - 累计收款，不落订单实收字段 */
    BizPaymentRecord receive(PaymentReceiveCmd cmd);

    List<BizPaymentRecord> selectList(BizPaymentRecord query);
}
