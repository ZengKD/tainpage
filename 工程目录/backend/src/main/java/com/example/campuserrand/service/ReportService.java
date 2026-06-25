package com.example.campuserrand.service;

import com.example.campuserrand.dto.request.ReportRequest;
import com.example.campuserrand.entity.Report;

import java.util.List;
import java.util.Map;

public interface ReportService {
    Map<String, Object> addReport(Long userId, ReportRequest request);
    List<Report> getReportList(Long userId);
}