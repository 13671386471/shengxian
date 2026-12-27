package com.ruoyi.biz.util;

/**
 * 报价三级匹配 SQL（客户专属 > 客户等级 > 默认），供 PriceItemMapper 使用。
 * 命中价格仅作默认带出值，开单可人工改价，最终单价固化为销售明细快照。
 */
public class PriceUtil
{
    public static final String MATCH_PRICE_SQL =
        "SELECT pi.sale_price, pp.target_type " +
        "FROM biz_price_item pi " +
        "JOIN biz_price_plan pp ON pi.plan_id = pp.id " +
        "WHERE pi.product_id = #{productId} " +
        "  AND pi.del_flag = '0' AND pp.del_flag = '0' " +
        "  AND pp.status = '0' " +
        "  AND pp.effective_time <= NOW() " +
        "  AND (pp.expire_time IS NULL OR pp.expire_time >= NOW()) " +
        "  AND ( " +
        "    (pp.target_type = 'CUSTOMER' AND pp.target_id = #{customerId}) " +
        "    OR (pp.target_type = 'LEVEL' AND pp.target_id = " +
        "        (SELECT level FROM biz_customer WHERE id = #{customerId} AND del_flag='0')) " +
        "    OR (pp.target_type = 'DEFAULT') " +
        "  ) " +
        "ORDER BY CASE pp.target_type WHEN 'CUSTOMER' THEN 1 WHEN 'LEVEL' THEN 2 ELSE 3 END, " +
        "         pp.effective_time DESC " +
        "LIMIT 1";
}
