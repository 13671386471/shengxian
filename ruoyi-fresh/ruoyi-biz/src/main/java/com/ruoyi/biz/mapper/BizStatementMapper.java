package com.ruoyi.biz.mapper;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.biz.domain.entity.BizStatement;
/** 对账单 Mapper（阶段 5 / WBS B8） */
public interface BizStatementMapper {
    int insert(BizStatement entity);
    BizStatement selectById(Long id);
    List<BizStatement> selectList(BizStatement query);
    BizStatement selectByCustomerPeriod(@Param("customerId") Long customerId, @Param("period") String period);
    /** 期初欠款：本期开始前的应收合计（仅已发货订单） */
    BigDecimal beginReceivable(@Param("customerId") Long customerId, @Param("periodStart") String periodStart);
    /** 期初已收：本期开始前对应订单的收款合计 */
    BigDecimal beginReceived(@Param("customerId") Long customerId, @Param("periodStart") String periodStart);
    BigDecimal occurredAmount(@Param("customerId") Long customerId, @Param("periodStart") String periodStart, @Param("periodEnd") String periodEnd);
    BigDecimal receivedAmount(@Param("customerId") Long customerId, @Param("periodStart") String periodStart, @Param("periodEnd") String periodEnd);
    List<Map<String,Object>> periodOrders(@Param("customerId") Long customerId,
        @Param("periodStart") String periodStart, @Param("periodEnd") String periodEnd);
}
