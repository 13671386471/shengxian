package com.ruoyi.biz.job;
import java.math.BigDecimal; import java.util.Arrays; import java.util.List;
import org.springframework.beans.factory.annotation.Autowired; import org.springframework.stereotype.Component;
import com.ruoyi.biz.constant.BizConstants; import com.ruoyi.biz.domain.bo.BizInventoryChangeCmd;
import com.ruoyi.biz.domain.entity.BizSalesItem; import com.ruoyi.biz.enums.InventoryBizType;
import com.ruoyi.biz.mapper.BizSalesItemMapper; import com.ruoyi.biz.service.InventoryService;
import com.ruoyi.common.exception.ServiceException; import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.service.ISysConfigService;
/** 预占超时释放：超过 N 小时未确认的锁定库存回滚（阶段 5 / 10.1） */
@Component("bizLockTimeoutJob")
public class BizLockTimeoutJob {
    @Autowired private BizSalesItemMapper salesItemMapper;
    @Autowired private InventoryService inventoryService;
    @Autowired private ISysConfigService configService;
    public void execute() {
        List<BizSalesItem> items=salesItemMapper.selectLockedTimeout(
            Arrays.asList("WAIT_SORT","SORTING","WAIT_DELIVERY"),hours());
        for(BizSalesItem it:items){
            if(it.getLockAreaId()==null || it.getLockedQty()==null || it.getLockedQty().compareTo(BigDecimal.ZERO)<=0) continue;
            BizInventoryChangeCmd cmd=new BizInventoryChangeCmd();
            cmd.setBizType(InventoryBizType.UNLOCK.code());
            cmd.setBizNo("LOCK_TIMEOUT_"+it.getId());
            cmd.setProductId(it.getProductId()); cmd.setAreaId(it.getLockAreaId());
            cmd.setLockDelta(it.getLockedQty().negate());
            try{
                inventoryService.change(cmd);
                salesItemMapper.updateLock(it.getId(),BigDecimal.ZERO,null,"system");
            }catch(ServiceException e){
                // 冻结库区等场景不强制释放，交由下一轮任务或人工处理
            }
        }
    }
    private int hours(){
        String v=configService.selectConfigByKey(BizConstants.KEY_LOCK_TIMEOUT_HOURS);
        if(StringUtils.isEmpty(v)) return 24;
        try{return Integer.parseInt(v.trim());}catch(NumberFormatException e){return 24;}
    }
}
