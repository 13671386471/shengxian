package com.ruoyi.biz.service;

import java.util.List;
import com.ruoyi.biz.domain.bo.BizInventoryChangeCmd;

/**
 * 库存变动唯一入口（编码红线#3）
 * 所有业务 Service 只能通过本接口改动 biz_inventory 与 biz_inventory_flow，
 * 禁止直接 UPDATE biz_inventory。
 */
public interface InventoryService
{
    void change(BizInventoryChangeCmd cmd);

    /** 一次操作涉及多个 (productId, areaId) 时，内部按主键升序依次行锁 */
    void changeBatch(List<BizInventoryChangeCmd> cmds);
}
