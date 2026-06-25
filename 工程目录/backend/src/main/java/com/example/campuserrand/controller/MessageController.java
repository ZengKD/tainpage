package com.example.campuserrand.controller;

import com.example.campuserrand.dto.request.MessageSendRequest;
import com.example.campuserrand.dto.response.ApiResponse;
import com.example.campuserrand.entity.OrderMsg;
import com.example.campuserrand.service.MessageService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/message")
public class MessageController {
    
    private final MessageService messageService;
    
    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }
    
    @PostMapping("/send")
    public ApiResponse<Map<String, Object>> sendMessage(HttpServletRequest request,
                                                        @Valid @RequestBody MessageSendRequest messageRequest) {
        Long userId = (Long) request.getAttribute("userId");
        Map<String, Object> result = messageService.sendMessage(userId, messageRequest);
        return ApiResponse.success("发送成功", result);
    }
    
    @GetMapping("/order/{orderId}")
    public ApiResponse<List<OrderMsg>> getMessageList(HttpServletRequest request,
                                                      @PathVariable Long orderId) {
        Long userId = (Long) request.getAttribute("userId");
        List<OrderMsg> messages = messageService.getMessageList(userId, orderId);
        return ApiResponse.success("查询成功", messages);
    }
}