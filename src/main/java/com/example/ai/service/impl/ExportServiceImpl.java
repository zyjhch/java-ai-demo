package com.example.ai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.ai.entity.Export;
import com.example.ai.mapper.ExportMapper;
import com.example.ai.service.ExportService;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.FileInputStream;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class ExportServiceImpl extends ServiceImpl<ExportMapper, Export> implements ExportService {

    @Override
    @Transactional
    public int importFromExcel(String filePath) {
        log.info("开始导入Excel文件: {}", filePath);
        int count = 0;
        
        try (FileInputStream fis = new FileInputStream(new File(filePath));
             Workbook workbook = new XSSFWorkbook(fis)) {
            
            Sheet sheet = workbook.getSheetAt(0);
            List<Export> exports = new ArrayList<>();
            
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                
                Export export = new Export();
                export.setOrderId(getCellValueAsString(row.getCell(0)));
                
                Cell amountCell = row.getCell(1);
                if (amountCell != null) {
                    String val = getCellValueAsString(amountCell);
                    if (val != null && !val.isEmpty()) {
                        export.setAmountPaid(new BigDecimal(val));
                    }
                }
                
                export.setRemark(getCellValueAsString(row.getCell(2)));
                
                Cell timeCell = row.getCell(3);
                if (timeCell != null) {
                    String timeStr = getCellValueAsString(timeCell);
                    if (timeStr != null && !timeStr.isEmpty()) {
                        export.setCompletionTime(parseDateTime(timeStr));
                    }
                }
                
                if (export.getOrderId() != null && !export.getOrderId().isEmpty()) {
                    exports.add(export);
                }
            }
            
            if (!exports.isEmpty()) {
                saveBatch(exports);
                count = exports.size();
            }
            
            log.info("成功导入 {} 条数据", count);
            
        } catch (Exception e) {
            log.error("导入Excel失败", e);
            throw new RuntimeException("导入Excel失败: " + e.getMessage(), e);
        }
        
        return count;
    }

    @Override
    public List<Export> queryByConditions(LocalDateTime startTime, LocalDateTime endTime, String remarkKeyword) {
        LambdaQueryWrapper<Export> wrapper = new LambdaQueryWrapper<>();
        
        if (startTime != null) {
            wrapper.ge(Export::getCompletionTime, startTime);
        }
        if (endTime != null) {
            wrapper.le(Export::getCompletionTime, endTime);
        }
        if (remarkKeyword != null && !remarkKeyword.isEmpty()) {
            wrapper.like(Export::getRemark, remarkKeyword);
        }
        
        wrapper.orderByDesc(Export::getCompletionTime);
        return list(wrapper);
    }

    @Override
    public Workbook exportToExcel(LocalDateTime startTime, LocalDateTime endTime, List<String> remarkKeywords) {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("导出数据");
        
        Row headerRow = sheet.createRow(0);
        String[] headers = {"订单编号", "买家实付金额", "商家备注", "确认收货时间"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
        }
        
        int rowNum = 1;
        for (String keyword : remarkKeywords) {
            List<Export> exports = queryByConditions(startTime, endTime, keyword);
            for (Export exp : exports) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(exp.getOrderId() != null ? exp.getOrderId() : "");
                row.createCell(1).setCellValue(exp.getAmountPaid() != null ? exp.getAmountPaid().doubleValue() : 0);
                row.createCell(2).setCellValue(exp.getRemark() != null ? exp.getRemark() : "");
                row.createCell(3).setCellValue(exp.getCompletionTime() != null ? exp.getCompletionTime().toString() : "");
            }
        }
        
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }
        
        return workbook;
    }

    private String getCellValueAsString(Cell cell) {
        if (cell == null) return "";
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue();
            case NUMERIC -> DateUtil.isCellDateFormatted(cell) 
                ? cell.getLocalDateTimeCellValue().toString() 
                : String.valueOf((long) cell.getNumericCellValue());
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case FORMULA -> cell.getCellFormula();
            default -> "";
        };
    }

    private LocalDateTime parseDateTime(String dateStr) {
        try {
            String[] patterns = {"yyyy-MM-dd HH:mm:ss", "yyyy/MM/dd HH:mm:ss", "yyyy-MM-dd HH:mm", "yyyy/MM/dd HH:mm"};
            for (String pattern : patterns) {
                try {
                    return LocalDateTime.parse(dateStr, java.time.format.DateTimeFormatter.ofPattern(pattern));
                } catch (Exception ignored) {}
            }
            return LocalDateTime.parse(dateStr.replace("/", "-"));
        } catch (Exception e) {
            log.warn("无法解析日期: {}", dateStr);
            return null;
        }
    }
}
