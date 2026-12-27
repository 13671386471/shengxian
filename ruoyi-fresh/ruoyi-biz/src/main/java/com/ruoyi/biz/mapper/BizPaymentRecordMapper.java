package com.ruoyi.biz.mapper;

import java.math.BigDecimal;
import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.biz.domain.entity.BizPaymentRecord;

/** 收款记录 Mapper（不可改删，阶段 3 / WBS B6） */
public interface BizPaymentRecordMapper
{
    int insert(BizPaymentRecord entity);
    BizPaymentRecord selectById(Long id);
    List<BizPaymentRecord> selectList(BizPaymentRecord query);
    BigDecimal sumBySalesId(Long salesId);
    BigDecimal sumByCustomer(@Param("customerId") Long customerId,
                             @Param("beginTime") String beginTime,
                             @Param("endTime") String endTime);
}
