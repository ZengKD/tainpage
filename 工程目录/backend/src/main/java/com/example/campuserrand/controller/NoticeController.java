package com.example.campuserrand.controller;

import com.example.campuserrand.dto.response.ApiResponse;
import com.example.campuserrand.dto.response.PageResponse;
import com.example.campuserrand.entity.SysNotice;
import com.example.campuserrand.service.NoticeService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/notice")
public class NoticeController {
    
    private final NoticeService noticeService;
    
    public NoticeController(NoticeService noticeService) {
        this.noticeService = noticeService;
    }
    
    @GetMapping("/list")
    public ApiResponse<PageResponse<SysNotice>> getNoticeList(HttpServletRequest request,
                                                               @RequestParam(defaultValue = "1") Integer page,
                                                               @RequestParam(defaultValue = "10") Integer size) {
        Long userId = (Long) request.getAttribute("userId");
        PageResponse<SysNotice> response = noticeService.getNoticeList(userId, page, size);
        return ApiResponse.success("查询成功", response);
    }
    
    @PutMapping("/{noticeId}/read")
    public ApiResponse<Object> markRead(HttpServletRequest request,
                                         @PathVariable Long noticeId) {
        Long userId = (Long) request.getAttribute("userId");
        noticeService.markRead(userId, noticeId);
        return ApiResponse.success("已标记为已读");
    }
}