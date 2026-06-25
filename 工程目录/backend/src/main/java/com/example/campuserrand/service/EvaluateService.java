package com.example.campuserrand.service;

import com.example.campuserrand.dto.request.EvaluateRequest;
import com.example.campuserrand.dto.response.PageResponse;
import com.example.campuserrand.entity.OrderEvaluate;

import java.util.Map;

public interface EvaluateService {
    Map<String, Object> addEvaluate(Long userId, EvaluateRequest request);
    void replyEvaluate(Long userId, Long evaluateId, String replyContent);
    PageResponse<OrderEvaluate> getEvaluateList(Long runnerId, Integer page, Integer size);
}