package com.example.ai.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.ai.entity.Export;
import org.apache.poi.ss.usermodel.Workbook;

import java.time.LocalDateTime;
import java.util.List;

public interface ExportService extends IService<Export> {
    
    int importFromExcel(String filePath);
    
    List<Export> queryByConditions(LocalDateTime startTime, LocalDateTime endTime, String remarkKeyword);
    
    Workbook exportToExcel(LocalDateTime startTime, LocalDateTime endTime, List<String> remarkKeywords);
}
