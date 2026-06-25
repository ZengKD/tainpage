package com.example.campuserrand.controller;

import com.example.campuserrand.dto.request.CancelOrderRequest;
import com.example.campuserrand.dto.request.OrderPublishRequest;
import com.example.campuserrand.dto.request.SelectRunnerRequest;
import com.example.campuserrand.dto.response.ApiResponse;
import com.example.campuserrand.dto.response.OrderResponse;
import com.example.campuserrand.dto.response.PageResponse;
import com.example.campuserrand.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/order")
public class OrderController {
    
    private final OrderService orderService;
    
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }
    
    @PostMapping("/publish")
    public ApiResponse<Map<String, Object>> publishOrder(HttpServletRequest request,
                                                         @Valid @RequestBody OrderPublishRequest orderRequest) {
        Long userId = (Long) request.getAttribute("userId");
        Map<String, Object> result = orderService.publishOrder(userId, orderRequest);
        return ApiResponse.success("发布成功", result);
    }
    
    @GetMapping("/list")
    public ApiResponse<PageResponse<OrderResponse>> getOrderList(HttpServletRequest request,
                                                                 @RequestParam(required = false) Integer status,
                                                                 @RequestParam(defaultValue = "1") Integer page,
                                                                 @RequestParam(defaultValue = "10") Integer size) {
        Long userId = (Long) request.getAttribute("userId");
        PageResponse<OrderResponse> response = orderService.getOrderList(userId, status, page, size);
        return ApiResponse.success("查询成功", response);
    }
    
    @GetMapping("/pending-list")
    public ApiResponse<PageResponse<OrderResponse>> getPendingOrderList(HttpServletRequest request,
                                                                        @RequestParam(defaultValue = "1") Integer page,
                                                                        @RequestParam(defaultValue = "10") Integer size) {
        Long userId = (Long) request.getAttribute("userId");
        PageResponse<OrderResponse> response = orderService.getPendingOrderList(userId, page, size);
        return ApiResponse.success("查询成功", response);
    }
    
    @GetMapping("/{orderId}")
    public ApiResponse<OrderResponse> getOrderDetail(HttpServletRequest request,
                                                      @PathVariable Long orderId) {
        Long userId = (Long) request.getAttribute("userId");
        OrderResponse response = orderService.getOrderDetail(userId, orderId);
        return ApiResponse.success("查询成功", response);
    }
    
    @PostMapping("/{orderId}/accept")
    public ApiResponse<Map<String, Object>> acceptOrder(HttpServletRequest request,
                                                        @PathVariable Long orderId) {
        Long userId = (Long) request.getAttribute("userId");
        Map<String, Object> result = orderService.acceptOrder(userId, orderId);
        return ApiResponse.success("抢单成功", result);
    }
    
    @PutMapping("/{orderId}/select")
    public ApiResponse<Map<String, Object>> selectRunner(HttpServletRequest request,
                                                         @PathVariable Long orderId,
                                                         @Valid @RequestBody SelectRunnerRequest selectRequest) {
        Long userId = (Long) request.getAttribute("userId");
        Map<String, Object> result = orderService.selectRunner(userId, orderId, selectRequest);
        return ApiResponse.success("选择成功", result);
    }
    
    @PutMapping("/{orderId}/pickup")
    public ApiResponse<Map<String, Object>> pickupOrder(HttpServletRequest request,
                                                        @PathVariable Long orderId) {
        Long userId = (Long) request.getAttribute("userId");
        Map<String, Object> result = orderService.pickupOrder(userId, orderId);
        return ApiResponse.success("确认取件成功", result);
    }
    
    @PutMapping("/{orderId}/deliver")
    public ApiResponse<Map<String, Object>> deliverOrder(HttpServletRequest request,
                                                         @PathVariable Long orderId) {
        Long userId = (Long) request.getAttribute("userId");
        Map<String, Object> result = orderService.deliverOrder(userId, orderId);
        return ApiResponse.success("确认送达成功", result);
    }
    
    @PutMapping("/{orderId}/complete")
    public ApiResponse<Map<String, Object>> completeOrder(HttpServletRequest request,
                                                          @PathVariable Long orderId) {
        Long userId = (Long) request.getAttribute("userId");
        Map<String, Object> result = orderService.completeOrder(userId, orderId);
        return ApiResponse.success("订单完成", result);
    }
    
    @PutMapping("/{orderId}/cancel")
    public ApiResponse<Map<String, Object>> cancelOrder(HttpServletRequest request,
                                                        @PathVariable Long orderId,
                                                        @RequestBody(required = false) CancelOrderRequest cancelRequest) {
        Long userId = (Long) request.getAttribute("userId");
        String cancelReason = cancelRequest != null ? cancelRequest.getCancelReason() : "";
        Map<String, Object> result = orderService.cancelOrder(userId, orderId, cancelReason);
        return ApiResponse.success("订单已取消", result);
    }
    
    @GetMapping("/search")
    public ApiResponse<PageResponse<OrderResponse>> searchOrder(HttpServletRequest request,
                                                                @RequestParam(required = false) String keyword,
                                                                @RequestParam(required = false) Integer orderType,
                                                                @RequestParam(required = false) String startTime,
                                                                @RequestParam(required = false) String endTime,
                                                                @RequestParam(defaultValue = "1") Integer page,
                                                                @RequestParam(defaultValue = "10") Integer size) {
        Long userId = (Long) request.getAttribute("userId");
        PageResponse<OrderResponse> response = orderService.getOrderList(userId, null, page, size);
        return ApiResponse.success("查询成功", response);
    }
}