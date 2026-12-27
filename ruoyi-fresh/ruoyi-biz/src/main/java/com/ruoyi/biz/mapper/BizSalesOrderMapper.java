package com.ruoyi.biz.mapper;

import java.math.BigDecimal;
import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.biz.domain.entity.BizSalesOrder;

/** 销售订单 Mapper（阶段 3 / WBS B6） */
public interface BizSalesOrderMapper
{
    int insert(BizSalesOrder entity);
    BizSalesOrder selectById(Long id);
    BizSalesOrder selectForUpdate(Long id);
    List<BizSalesOrder> selectList(BizSalesOrder query);
    /** 待分拣订单（生成分拣任务的数据源） */
    List<BizSalesOrder> selectWaitSort(@Param("deliveryDate") String deliveryDate,
                                       @Param("deliveryUserId") Long deliveryUserId);
    /** 待配送订单（小程序配送任务） */
    List<BizSalesOrder> selectWaitDelivery(@Param("deliveryUserId") Long deliveryUserId);
    int update(BizSalesOrder entity);
    int updateStatus(BizSalesOrder entity);
    int updateSettlement(BizSalesOrder entity);
    int deleteById(Long id);
    /** 累计行应收，用于应收金额重算 */
    BigDecimal sumLineAmount(Long salesId);
}
