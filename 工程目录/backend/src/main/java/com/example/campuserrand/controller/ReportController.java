package com.example.campuserrand.controller;

import com.example.campuserrand.dto.request.ReportRequest;
import com.example.campuserrand.dto.response.ApiResponse;
import com.example.campuserrand.entity.Report;
import com.example.campuserrand.service.ReportService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/report")
public class ReportController {
    
    private final ReportService reportService;
    
    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }
    
    @PostMapping("/add")
    public ApiResponse<Map<String, Object>> addReport(HttpServletRequest request,
                                                      @Valid @RequestBody ReportRequest reportRequest) {
        Long userId = (Long) request.getAttribute("userId");
        Map<String, Object> result = reportService.addReport(userId, reportRequest);
        return ApiResponse.success("举报成功，等待处理", result);
    }
    
    @GetMapping("/list")
    public ApiResponse<List<Report>> getReportList(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<Report> reports = reportService.getReportList(userId);
        return ApiResponse.success("查询成功", reports);
    }
}