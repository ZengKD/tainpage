package com.example.campuserrand.service.impl;

import com.example.campuserrand.dto.request.ReportRequest;
import com.example.campuserrand.entity.Report;
import com.example.campuserrand.mapper.ReportMapper;
import com.example.campuserrand.service.ReportService;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReportServiceImpl implements ReportService {
    
    private final ReportMapper reportMapper;
    
    public ReportServiceImpl(ReportMapper reportMapper) {
        this.reportMapper = reportMapper;
    }
    
    @Override
    public Map<String, Object> addReport(Long userId, ReportRequest request) {
        Report report = new Report();
        report.setReporterId(userId);
        report.setTargetType(request.getTargetType());
        report.setTargetId(request.getTargetId());
        report.setReportReason(request.getReportReason());
        report.setHandleStatus(1);
        
        reportMapper.insert(report);
        
        Map<String, Object> result = new HashMap<>();
        result.put("reportId", report.getReportId());
        result.put("handleStatus", report.getHandleStatus());
        
        return result;
    }
    
    @Override
    public List<Report> getReportList(Long userId) {
        return reportMapper.findByReporterId(userId);
    }
}