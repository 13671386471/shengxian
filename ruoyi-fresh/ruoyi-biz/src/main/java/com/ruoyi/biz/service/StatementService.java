package com.ruoyi.biz.service;
import java.util.List;
import com.ruoyi.biz.domain.bo.StatementGenerateCmd;
import com.ruoyi.biz.domain.entity.BizStatement;
/** 对账单（阶段 5 / 设计文档 6.9） */
public interface StatementService {
    BizStatement generate(StatementGenerateCmd cmd);
    List<BizStatement> selectList(BizStatement query);
    BizStatement selectById(Long id);
    BizStatement selectByCustomerPeriod(Long customerId,String period);
}
