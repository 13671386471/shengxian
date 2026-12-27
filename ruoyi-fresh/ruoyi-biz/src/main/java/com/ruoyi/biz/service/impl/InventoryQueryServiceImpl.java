package com.ruoyi.biz.service.impl;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.biz.domain.entity.BizInventory;
import com.ruoyi.biz.domain.entity.BizInventoryFlow;
import com.ruoyi.biz.mapper.BizInventoryFlowMapper;
import com.ruoyi.biz.mapper.BizInventoryMapper;
import com.ruoyi.biz.service.InventoryQueryService;
@Service
public class InventoryQueryServiceImpl implements InventoryQueryService {
    @Autowired private BizInventoryMapper inventoryMapper;
    @Autowired private BizInventoryFlowMapper flowMapper;
    @Override public List<BizInventory> selectInventory(Long productId, Long areaId) { return inventoryMapper.selectList(productId, areaId); }
    @Override public List<BizInventoryFlow> selectFlow(String bizNo, Long productId, Long areaId, String bizType, String beginTime, String endTime) {
        return flowMapper.selectList(bizNo, productId, areaId, bizType, beginTime, endTime);
    }
}
