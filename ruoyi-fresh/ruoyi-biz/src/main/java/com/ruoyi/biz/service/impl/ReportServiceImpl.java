package com.ruoyi.biz.service.impl;
import java.util.List; import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired; import org.springframework.stereotype.Service;
import com.ruoyi.biz.mapper.BizReportMapper; import com.ruoyi.biz.service.BaseBizService; import com.ruoyi.biz.service.ReportService;
@Service
public class ReportServiceImpl extends BaseBizService implements ReportService {
    @Autowired private BizReportMapper reportMapper;
    private String dim(String d){ return "year".equals(d)||"month".equals(d)?d:"day"; }
    @Override public List<Map<String,Object>> purchase(String d,String b,String e,Long s,String c){ return reportMapper.purchase(dim(d),b,e,s,c); }
    @Override public List<Map<String,Object>> sales(String d,String b,String e,Long cu,String c,Long sm){
        if(isSalesmanOnly()) sm=currentUserId();
        return reportMapper.sales(dim(d),b,e,cu,c,sm);
    }
    @Override public List<Map<String,Object>> loss(String d,String b,String e,String st){ return reportMapper.loss(dim(d),b,e,st); }
    @Override public List<Map<String,Object>> debt(Long cu,Long sm){
        if(isSalesmanOnly()) sm=currentUserId();
        return reportMapper.debt(cu,sm);
    }
}
