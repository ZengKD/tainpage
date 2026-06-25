package com.example.campuserrand.controller;

import com.example.campuserrand.dto.request.EvaluateRequest;
import com.example.campuserrand.dto.response.ApiResponse;
import com.example.campuserrand.dto.response.PageResponse;
import com.example.campuserrand.entity.OrderEvaluate;
import com.example.campuserrand.service.EvaluateService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/evaluate")
public class EvaluateController {
    
    private final EvaluateService evaluateService;
    
    public EvaluateController(EvaluateService evaluateService) {
        this.evaluateService = evaluateService;
    }
    
    @PostMapping("/add")
    public ApiResponse<Map<String, Object>> addEvaluate(HttpServletRequest request,
                                                        @Valid @RequestBody EvaluateRequest evaluateRequest) {
        Long userId = (Long) request.getAttribute("userId");
        Map<String, Object> result = evaluateService.addEvaluate(userId, evaluateRequest);
        return ApiResponse.success("评价成功", result);
    }
    
    @PostMapping("/{evaluateId}/reply")
    public ApiResponse<Object> replyEvaluate(HttpServletRequest request,
                                              @PathVariable Long evaluateId,
                                              @RequestBody Map<String, String> body) {
        Long userId = (Long) request.getAttribute("userId");
        String replyContent = body.get("replyContent");
        evaluateService.replyEvaluate(userId, evaluateId, replyContent);
        return ApiResponse.success("回复成功");
    }
    
    @GetMapping("/list")
    public ApiResponse<PageResponse<OrderEvaluate>> getEvaluateList(HttpServletRequest request,
                                                                    @RequestParam(defaultValue = "1") Integer page,
                                                                    @RequestParam(defaultValue = "10") Integer size) {
        Long userId = (Long) request.getAttribute("userId");
        PageResponse<OrderEvaluate> response = evaluateService.getEvaluateList(userId, page, size);
        return ApiResponse.success("查询成功", response);
    }
}