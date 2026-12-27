package com.ruoyi.biz.job;
import java.util.List; import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired; import org.springframework.stereotype.Component;
import com.ruoyi.biz.mapper.BizReportMapper; import com.ruoyi.biz.service.HomeTodoService;
/** 库存预警扫描：可用库存低于最低阈值写入首页待办（阶段 5 / 10.1） */
@Component("bizStockWarnJob")
public class BizStockWarnJob {
    @Autowired private BizReportMapper reportMapper;
    @Autowired private HomeTodoService homeTodoService;
    public void execute() {
        List<Map<String,Object>> rows=reportMapper.stockWarn();
        for(Map<String,Object> r:rows){
            String field="stock:"+r.get("product_id")+":"+r.get("area_id");
            homeTodoService.write(field,
                r.get("product_name")+"（"+r.get("area_name")+"）可用 "+r.get("available_qty")+"，低于阈值 "+r.get("min_stock"));
        }
    }
}
