package com.ruoyi.biz.mapper;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;
/** 多维汇总报表 Mapper（阶段 5 / WBS B8） */
public interface BizReportMapper {
    List<Map<String,Object>> purchase(@Param("dim") String dim, @Param("beginTime") String beginTime,
        @Param("endTime") String endTime, @Param("supplierId") Long supplierId, @Param("category") String category);
    List<Map<String,Object>> sales(@Param("dim") String dim, @Param("beginTime") String beginTime,
        @Param("endTime") String endTime, @Param("customerId") Long customerId,
        @Param("category") String category, @Param("salesmanId") Long salesmanId);
    List<Map<String,Object>> loss(@Param("dim") String dim, @Param("beginTime") String beginTime,
        @Param("endTime") String endTime, @Param("lossStage") String lossStage);
    List<Map<String,Object>> debt(@Param("customerId") Long customerId, @Param("salesmanId") Long salesmanId);
    /** 首页待办：账期 3 天内到期且未结清订单 */
    List<Map<String,Object>> creditRemind(@Param("days") int days);
    /** 首页待办：可用库存低于阈值 */
    List<Map<String,Object>> stockWarn();
    /** 导出预计行数 */
    long countExport(@Param("type") String type, @Param("beginTime") String beginTime,
                     @Param("endTime") String endTime, @Param("salesmanId") Long salesmanId);
    /** 导出明细数据 */
    List<Map<String,Object>> exportData(@Param("type") String type, @Param("beginTime") String beginTime,
                     @Param("endTime") String endTime, @Param("salesmanId") Long salesmanId);
}
