package com.ruoyi.biz.enums;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

/** 采购单状态机（设计文档 5.1） */
public enum PurchaseOrderStatus
{
    WAIT_ARRIVAL, PARTIAL_ARRIVAL, COMPLETED, PARTIAL_CLOSED, REJECT_CLOSED, CANCELLED;

    public static final Set<String> TERMINAL = Arrays.stream(new String[] {
        COMPLETED.name(), PARTIAL_CLOSED.name(), REJECT_CLOSED.name(), CANCELLED.name()
    }).collect(Collectors.toSet());

    public static boolean isTerminal(String status)
    {
        return TERMINAL.contains(status);
    }
}
