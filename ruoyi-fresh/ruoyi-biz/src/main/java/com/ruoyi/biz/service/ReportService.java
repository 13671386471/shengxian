package com.ruoyi.biz.service;
import java.util.List; import java.util.Map;
/** 多维汇总报表（阶段 5 / WBS B8） */
public interface ReportService {
    List<Map<String,Object>> purchase(String dim,String beginTime,String endTime,Long supplierId,String category);
    List<Map<String,Object>> sales(String dim,String beginTime,String endTime,Long customerId,String category,Long salesmanId);
    List<Map<String,Object>> loss(String dim,String beginTime,String endTime,String lossStage);
    List<Map<String,Object>> debt(Long customerId,Long salesmanId);
}
