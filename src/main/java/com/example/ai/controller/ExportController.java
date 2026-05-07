package com.example.ai.controller;

import com.example.ai.entity.Export;
import com.example.ai.service.ExportService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@RestController
@RequestMapping("/api/export")
public class ExportController {

    private final ExportService exportService;

    public ExportController(ExportService exportService) {
        this.exportService = exportService;
    }

    /**
     * 上传Excel文件导入数据
     */
    @PostMapping("/import")
    public ResponseEntity<Map<String, Object>> importExcel(@RequestParam("file") MultipartFile file) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 保存文件
            String tempPath = System.getProperty("java.io.tmpdir") + "/" + file.getOriginalFilename();
            file.transferTo(new java.io.File(tempPath));
            
            // 导入
            int count = exportService.importFromExcel(tempPath);
            
            result.put("success", true);
            result.put("message", "成功导入 " + count + " 条数据");
            result.put("count", count);
            
            // 删除临时文件
            new java.io.File(tempPath).delete();
            
        } catch (Exception e) {
            log.error("导入失败", e);
            result.put("success", false);
            result.put("message", "导入失败: " + e.getMessage());
        }
        
        return ResponseEntity.ok(result);
    }

    /**
     * 根据条件查询并导出Excel
     */
    @GetMapping("/export")
    public void exportExcel(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime,
            @RequestParam(required = false) String remarkKeywords,
            HttpServletResponse response) {
        
        try {
            // 解析备注关键词（支持逗号分隔多个）
            List<String> keywords = new ArrayList<>();
            if (remarkKeywords != null && !remarkKeywords.isEmpty()) {
                keywords.addAll(Arrays.asList(remarkKeywords.split(",")));
            }
            
            // 设置默认时间范围（如果没有指定）
            if (startTime == null) {
                startTime = LocalDateTime.of(2026, 4, 1, 0, 0, 0);
            }
            if (endTime == null) {
                endTime = LocalDateTime.of(2026, 4, 16, 0, 0, 0);
            }
            
            Workbook workbook = exportService.exportToExcel(startTime, endTime, keywords);
            
            // 发送响应
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("UTF-8");
            String filename = URLEncoder.encode("导出数据", StandardCharsets.UTF_8).replaceAll("\\+", "%20");
            response.setHeader("Content-Disposition", "attachment;filename=" + filename + ".xlsx");
            
            try (OutputStream os = response.getOutputStream()) {
                workbook.write(os);
            }
            workbook.close();
            
        } catch (IOException e) {
            log.error("导出失败", e);
            throw new RuntimeException("导出失败: " + e.getMessage());
        }
    }

    /**
     * 查询数据
     */
    @GetMapping("/query")
    public ResponseEntity<Map<String, Object>> query(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime,
            @RequestParam(required = false) String remarkKeyword) {
        
        Map<String, Object> result = new HashMap<>();
        
        List<Export> list = exportService.queryByConditions(startTime, endTime, remarkKeyword);
        
        result.put("success", true);
        result.put("data", list);
        result.put("total", list.size());
        
        return ResponseEntity.ok(result);
    }
}
