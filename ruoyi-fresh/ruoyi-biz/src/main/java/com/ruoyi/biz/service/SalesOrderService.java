package com.ruoyi.biz.service;

import java.util.List;
import com.ruoyi.biz.domain.bo.SalesOrderCancelCmd;
import com.ruoyi.biz.domain.bo.SalesOrderSaveCmd;
import com.ruoyi.biz.domain.bo.SalesPriceChangeCmd;
import com.ruoyi.biz.domain.entity.BizSalesItem;
import com.ruoyi.biz.domain.entity.BizSalesOrder;

/** 销售订单服务（阶段 3 / WBS B6） */
public interface SalesOrderService
{
    List<BizSalesOrder> selectList(BizSalesOrder query);

    BizSalesOrder selectById(Long id);

    List<BizSalesItem> selectItems(Long salesId);

    /** 待配送任务（小程序配送员，按 delivery_user_id 过滤） */
    List<BizSalesOrder> selectDeliverTasks(Long deliveryUserId);

    /** 开单：source 由调用方强制指定（PC / MINI），不接受客户端伪造 */
    Long create(SalesOrderSaveCmd cmd, String source);

    /** 编辑（仅待审核/待分拣可改） */
    void update(SalesOrderSaveCmd cmd);

    /** 人工改价并留痕（F-09） */
    void changePrice(SalesPriceChangeCmd cmd);

    /** 审核通过（仅开启 biz.order.needAudit 时使用） */
    void audit(Long id, String requestNo);

    /** 取消订单，释放未释放的锁定量（F-11） */
    void cancel(Long id, SalesOrderCancelCmd cmd);

    /** 状态机校验（5.2），非法流转抛 B1002 */
    void assertTransition(String current, String target);

    /** 配送备注（DELIVERING 可填） */
    void remark(Long id, String remark);

    /** 标记送达（DELIVERING -> COMPLETED） */
    void complete(Long id, String remark);
}
