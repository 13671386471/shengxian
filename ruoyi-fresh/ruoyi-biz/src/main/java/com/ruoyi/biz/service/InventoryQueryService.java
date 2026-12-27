package com.ruoyi.biz.service;
import java.util.List;
import com.ruoyi.biz.domain.entity.BizInventory;
import com.ruoyi.biz.domain.entity.BizInventoryFlow;
/** 实时库存与流水查询（阶段 4 / WBS B4 补全） */
public interface InventoryQueryService {
    List<BizInventory> selectInventory(Long productId, Long areaId);
    List<BizInventoryFlow> selectFlow(String bizNo, Long productId, Long areaId, String bizType, String beginTime, String endTime);
}
