package com.ruoyi.biz.service;
import jakarta.servlet.http.HttpServletResponse;
/** 明细/汇总 Excel 导出（阶段 5 / S-02） */
public interface ExportService {
    void export(String type,String beginTime,String endTime,HttpServletResponse response) throws java.io.IOException;
}
