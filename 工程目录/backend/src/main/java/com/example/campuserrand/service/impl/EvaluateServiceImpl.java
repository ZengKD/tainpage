package com.example.campuserrand.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.campuserrand.dto.request.EvaluateRequest;
import com.example.campuserrand.dto.response.PageResponse;
import com.example.campuserrand.entity.OrderAccept;
import com.example.campuserrand.entity.OrderEvaluate;
import com.example.campuserrand.entity.OrderInfo;
import com.example.campuserrand.mapper.OrderAcceptMapper;
import com.example.campuserrand.mapper.OrderEvaluateMapper;
import com.example.campuserrand.mapper.OrderInfoMapper;
import com.example.campuserrand.service.EvaluateService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class EvaluateServiceImpl implements EvaluateService {
    
    private final OrderEvaluateMapper orderEvaluateMapper;
    private final OrderInfoMapper orderInfoMapper;
    private final OrderAcceptMapper orderAcceptMapper;
    
    public EvaluateServiceImpl(OrderEvaluateMapper orderEvaluateMapper, OrderInfoMapper orderInfoMapper,
                              OrderAcceptMapper orderAcceptMapper) {
        this.orderEvaluateMapper = orderEvaluateMapper;
        this.orderInfoMapper = orderInfoMapper;
        this.orderAcceptMapper = orderAcceptMapper;
    }
    
    @Override
    @Transactional
    public Map<String, Object> addEvaluate(Long userId, EvaluateRequest request) {
        OrderInfo order = orderInfoMapper.selectById(request.getOrderId());
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        
        if (!order.getPublisherId().equals(userId)) {
            throw new IllegalArgumentException("无权评价");
        }
        
        if (order.getOrderStatus() != 5) {
            throw new IllegalArgumentException("订单未完成，不能评价");
        }
        
        OrderEvaluate existing = orderEvaluateMapper.selectOne(
                new LambdaQueryWrapper<OrderEvaluate>()
                        .eq(OrderEvaluate::getOrderId, request.getOrderId())
        );
        if (existing != null) {
            throw new IllegalArgumentException("您已经评价过该订单");
        }
        
        OrderAccept accept = orderAcceptMapper.selectOne(
                new LambdaQueryWrapper<OrderAccept>()
                        .eq(OrderAccept::getOrderId, request.getOrderId())
                        .eq(OrderAccept::getIsSelected, 1)
        );
        if (accept == null) {
            throw new IllegalArgumentException("该订单没有骑手");
        }
        
        OrderEvaluate evaluate = new OrderEvaluate();
        evaluate.setOrderId(request.getOrderId());
        evaluate.setCommentatorId(userId);
        evaluate.setRunnerId(accept.getRunnerId());
        evaluate.setStarRating(request.getStarRating());
        evaluate.setCommentContent(request.getCommentContent());
        evaluate.setEvaluateImages(request.getEvaluateImages());
        evaluate.setIsAnonymous(request.getIsAnonymous() != null ? request.getIsAnonymous() : 0);
        evaluate.setCommentDate(LocalDateTime.now());
        evaluate.setStatus(1);
        
        orderEvaluateMapper.insert(evaluate);
        
        Map<String, Object> result = new HashMap<>();
        result.put("evaluateId", evaluate.getEvaluateId());
        
        return result;
    }
    
    @Override
    public void replyEvaluate(Long userId, Long evaluateId, String replyContent) {
        OrderEvaluate evaluate = orderEvaluateMapper.selectById(evaluateId);
        if (evaluate == null) {
            throw new IllegalArgumentException("评价不存在");
        }
        
        if (!evaluate.getRunnerId().equals(userId)) {
            throw new IllegalArgumentException("无权回复");
        }
        
        evaluate.setReplyContent(replyContent);
        evaluate.setReplyTime(LocalDateTime.now());
        orderEvaluateMapper.updateById(evaluate);
    }
    
    @Override
    public PageResponse<OrderEvaluate> getEvaluateList(Long runnerId, Integer page, Integer size) {
        Page<OrderEvaluate> pageParam = new Page<>(page != null ? page : 1, size != null ? size : 10);
        
        LambdaQueryWrapper<OrderEvaluate> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderEvaluate::getRunnerId, runnerId);
        wrapper.eq(OrderEvaluate::getStatus, 1);
        wrapper.orderByDesc(OrderEvaluate::getCommentDate);
        
        Page<OrderEvaluate> evaluatePage = orderEvaluateMapper.selectPage(pageParam, wrapper);
        
        return new PageResponse<>(evaluatePage.getRecords(), evaluatePage.getTotal(),
                (int) evaluatePage.getCurrent(), (int) evaluatePage.getSize());
    }
}