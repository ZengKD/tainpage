package com.example.campuserrand.service;

import com.example.campuserrand.dto.request.MessageSendRequest;
import com.example.campuserrand.entity.OrderMsg;

import java.util.List;
import java.util.Map;

public interface MessageService {
    Map<String, Object> sendMessage(Long userId, MessageSendRequest request);
    List<OrderMsg> getMessageList(Long userId, Long orderId);
}