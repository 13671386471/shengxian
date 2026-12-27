package com.ruoyi.biz.enums;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/** 销售订单状态机（设计文档 5.2），非法流转抛 B1002 */
public enum SalesOrderStatus
{
    WAIT_AUDIT, WAIT_SORT, SORTING, WAIT_DELIVERY, DELIVERING, COMPLETED, CANCELLED;

    /** 允许取消的未发货状态 */
    public static final Set<String> CANCELLABLE = Arrays.stream(new String[] {
        WAIT_AUDIT.name(), WAIT_SORT.name(), SORTING.name(), WAIT_DELIVERY.name()
    }).collect(Collectors.toSet());

    /** 已发货、允许登记收款的状态 */
    public static final Set<String> DELIVERED = Arrays.stream(new String[] {
        DELIVERING.name(), COMPLETED.name()
    }).collect(Collectors.toSet());

    private static final Map<String, Set<String>> ALLOWED = new HashMap<>();
    static
    {
        put(WAIT_AUDIT, WAIT_SORT, CANCELLED);
        put(WAIT_SORT, SORTING, CANCELLED);
        put(SORTING, WAIT_DELIVERY, CANCELLED);
        put(WAIT_DELIVERY, DELIVERING, CANCELLED);
        put(DELIVERING, COMPLETED);
    }

    private static void put(SalesOrderStatus from, SalesOrderStatus... targets)
    {
        ALLOWED.put(from.name(), Arrays.stream(targets).map(Enum::name).collect(Collectors.toSet()));
    }

    public static boolean can(String current, String target)
    {
        Set<String> targets = ALLOWED.get(current);
        return targets != null && targets.contains(target);
    }

    public static boolean assertTransition(String current, String target)
    {
        return can(current, target);
    }
}
