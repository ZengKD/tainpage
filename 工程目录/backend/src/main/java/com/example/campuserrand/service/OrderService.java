package com.example.campuserrand.service;

import com.example.campuserrand.dto.request.OrderPublishRequest;
import com.example.campuserrand.dto.request.SelectRunnerRequest;
import com.example.campuserrand.dto.response.OrderResponse;
import com.example.campuserrand.dto.response.PageResponse;

import java.util.Map;

public interface OrderService {
    Map<String, Object> publishOrder(Long userId, OrderPublishRequest request);
    PageResponse<OrderResponse> getOrderList(Long userId, Integer status, Integer page, Integer size);
    PageResponse<OrderResponse> getPendingOrderList(Long userId, Integer page, Integer size);
    OrderResponse getOrderDetail(Long userId, Long orderId);
    Map<String, Object> acceptOrder(Long userId, Long orderId);
    Map<String, Object> selectRunner(Long userId, Long orderId, SelectRunnerRequest request);
    Map<String, Object> pickupOrder(Long userId, Long orderId);
    Map<String, Object> deliverOrder(Long userId, Long orderId);
    Map<String, Object> completeOrder(Long userId, Long orderId);
    Map<String, Object> cancelOrder(Long userId, Long orderId, String cancelReason);
}