package com.example.campuserrand.service.impl;

import com.example.campuserrand.dto.request.MessageSendRequest;
import com.example.campuserrand.entity.OrderInfo;
import com.example.campuserrand.entity.OrderMsg;
import com.example.campuserrand.mapper.OrderInfoMapper;
import com.example.campuserrand.mapper.OrderMsgMapper;
import com.example.campuserrand.service.MessageService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class MessageServiceImpl implements MessageService {
    
    private final OrderMsgMapper orderMsgMapper;
    private final OrderInfoMapper orderInfoMapper;
    
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    public MessageServiceImpl(OrderMsgMapper orderMsgMapper, OrderInfoMapper orderInfoMapper) {
        this.orderMsgMapper = orderMsgMapper;
        this.orderInfoMapper = orderInfoMapper;
    }
    
    @Override
    public Map<String, Object> sendMessage(Long userId, MessageSendRequest request) {
        OrderInfo order = orderInfoMapper.selectById(request.getOrderId());
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        
        if (!order.getPublisherId().equals(userId) && !isOrderRunner(order.getOrderId(), userId)) {
            throw new IllegalArgumentException("无权发送消息");
        }
        
        OrderMsg msg = new OrderMsg();
        msg.setOrderId(request.getOrderId());
        msg.setMsgType(request.getMsgType());
        msg.setMsgContent(request.getMsgContent());
        msg.setMsgImg(request.getMsgImg());
        msg.setIsRead(0);
        msg.setSendTime(LocalDateTime.now());
        msg.setSenderId(userId);
        msg.setReceiverId(request.getReceiverId());
        
        orderMsgMapper.insert(msg);
        
        Map<String, Object> result = new HashMap<>();
        result.put("msgId", msg.getMsgId());
        result.put("sendTime", msg.getSendTime().format(FORMATTER));
        
        return result;
    }
    
    @Override
    public List<OrderMsg> getMessageList(Long userId, Long orderId) {
        OrderInfo order = orderInfoMapper.selectById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        
        if (!order.getPublisherId().equals(userId) && !isOrderRunner(orderId, userId)) {
            throw new IllegalArgumentException("无权查看消息");
        }
        
        return orderMsgMapper.findByOrderId(orderId);
    }
    
    private boolean isOrderRunner(Long orderId, Long userId) {
        List<OrderMsg> msgs = orderMsgMapper.findByOrderId(orderId);
        return msgs.stream().anyMatch(m -> m.getSenderId().equals(userId));
    }
}