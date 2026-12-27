package com.ruoyi.biz.service.impl;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.biz.constant.BizConstants;
import com.ruoyi.biz.constant.BizErrorCode;
import com.ruoyi.biz.mapper.BizReportMapper;
import com.ruoyi.biz.service.BaseBizService;
import com.ruoyi.biz.service.ExportService;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.service.ISysConfigService;
import jakarta.servlet.http.HttpServletResponse;

/**
 * 明细/汇总 Excel 导出（阶段 5 / S-02）。
 * 行数上限由 biz.export.maxRows 控制（默认 50000），超限返回 B1005；
 * countExport 与 exportData 使用完全相同的时间口径，保证「校验行数 = 实际导出行数」。
 */
@Service
public class ExportServiceImpl extends BaseBizService implements ExportService
{
    private static final Map<String, String[]> COLUMNS = new LinkedHashMap<>();
    private static final Map<String, String> LABELS = new LinkedHashMap<>();
    static
    {
        COLUMNS.put("sales", new String[]{"biz_no:单号", "biz_time:时间", "party:客户", "product_name:商品",
            "qty:出库数量", "unit_cost:单位成本", "cost_amount:成本金额", "price:销售单价", "amount:应收金额"});
        COLUMNS.put("purchase", new String[]{"biz_no:单号", "biz_time:时间", "party:供应商", "product_name:商品",
            "qty:入库数量", "unit_cost:单位成本", "amount:入库金额"});
        COLUMNS.put("loss", new String[]{"biz_no:单号", "biz_time:时间", "product_name:商品", "qty:损耗数量",
            "biz_type:损耗环节", "remark:原因"});
        COLUMNS.put("payment", new String[]{"biz_no:收款单号", "biz_time:收款时间", "party:客户", "amount:金额",
            "biz_type:收款方式", "remark:核销订单"});
        COLUMNS.put("flow", new String[]{"biz_no:关联单号", "biz_time:时间", "biz_type:流水类型",
            "product_name:商品", "qty:变动量", "unit_cost:成本单价", "amount:金额"});
        COLUMNS.put("order", new String[]{"biz_no:订单号", "biz_time:下单日期", "party:客户", "amount:应收金额",
            "biz_type:状态"});
        LABELS.put("sales", "销售明细"); LABELS.put("purchase", "入库明细"); LABELS.put("loss", "损耗明细");
        LABELS.put("payment", "收款明细"); LABELS.put("flow", "库存流水"); LABELS.put("order", "销售订单");
    }

    @Autowired private BizReportMapper reportMapper;
    @Autowired private ISysConfigService configService;

    @Override
    public void export(String type, String beginTime, String endTime, HttpServletResponse response) throws IOException
    {
        if (!COLUMNS.containsKey(type))
        {
            throw new ServiceException("不支持的导出类型: " + type, BizErrorCode.PARAM_INVALID);
        }
        int maxRows = maxRows();
        Long sm = isSalesmanOnly() ? currentUserId() : null;
        long count = reportMapper.countExport(type, beginTime, endTime, sm);
        if (count > maxRows)
        {
            throw new ServiceException("导出数据量 " + count + " 行超过上限 " + maxRows + " 行，请缩小时间范围",
                BizErrorCode.EXPORT_LIMIT);
        }
        List<Map<String, Object>> rows = reportMapper.exportData(type, beginTime, endTime, sm);
        String[] cols = COLUMNS.get(type);
        String fileName = URLEncoder.encode(LABELS.get(type) + "_" + LocalDate.now(), StandardCharsets.UTF_8.name());
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        response.setHeader("Content-Disposition", "attachment;filename=" + fileName + ".xlsx");
        SXSSFWorkbook wb = new SXSSFWorkbook(500);
        try
        {
            Sheet sheet = wb.createSheet(LABELS.get(type));
            CellStyle head = wb.createCellStyle();
            Font font = wb.createFont();
            font.setBold(true);
            head.setFont(font);
            Row headRow = sheet.createRow(0);
            for (int c = 0; c < cols.length; c++)
            {
                Cell cell = headRow.createCell(c);
                cell.setCellValue(cols[c].split(":")[1]);
                cell.setCellStyle(head);
            }
            int r = 1;
            for (Map<String, Object> row : rows)
            {
                Row excelRow = sheet.createRow(r++);
                for (int c = 0; c < cols.length; c++)
                {
                    String key = cols[c].split(":")[0];
                    Object v = row.get(key);
                    Cell cell = excelRow.createCell(c);
                    if (v == null)
                    {
                        cell.setCellValue("");
                    }
                    else if (v instanceof Number)
                    {
                        cell.setCellValue(((Number) v).doubleValue());
                    }
                    else
                    {
                        cell.setCellValue(String.valueOf(v));
                    }
                }
            }
            wb.write(response.getOutputStream());
        }
        finally
        {
            wb.close();
        }
    }

    private int maxRows()
    {
        String v = configService.selectConfigByKey(BizConstants.KEY_EXPORT_MAX_ROWS);
        if (StringUtils.isEmpty(v))
        {
            return 50000;
        }
        try
        {
            return Integer.parseInt(v.trim());
        }
        catch (NumberFormatException e)
        {
            return 50000;
        }
    }
}
