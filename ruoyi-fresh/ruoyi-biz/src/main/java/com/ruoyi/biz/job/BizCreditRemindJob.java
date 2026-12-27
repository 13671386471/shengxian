package com.ruoyi.biz.job;
import java.util.List; import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired; import org.springframework.stereotype.Component;
import com.ruoyi.biz.constant.BizConstants; import com.ruoyi.biz.mapper.BizReportMapper;
import com.ruoyi.biz.service.HomeTodoService; import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.service.ISysConfigService;
/** 账期到期提醒：扫描 N 天内到期且未结清的客户，写入首页待办（阶段 5 / 10.1） */
@Component("bizCreditRemindJob")
public class BizCreditRemindJob {
    @Autowired private BizReportMapper reportMapper;
    @Autowired private HomeTodoService homeTodoService;
    @Autowired private ISysConfigService configService;
    public void execute() {
        int days=days();
        List<Map<String,Object>> rows=reportMapper.creditRemind(days);
        for(Map<String,Object> r:rows){
            String cid=String.valueOf(r.get("customer_id"));
            String name=String.valueOf(r.get("customer_name"));
            homeTodoService.write("credit:"+cid,
                name+" 欠款 "+r.get("unpaid_amount")+" 元，到期日 "+r.get("due_date"));
        }
    }
    private int days(){
        String v=configService.selectConfigByKey(BizConstants.KEY_CREDIT_REMIND_DAYS);
        if(StringUtils.isEmpty(v)) return 3;
        try{return Integer.parseInt(v.trim());}catch(NumberFormatException e){return 3;}
    }
}
