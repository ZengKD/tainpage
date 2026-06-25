package com.example.campuserrand.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.campuserrand.dto.request.OrderPublishRequest;
import com.example.campuserrand.dto.request.SelectRunnerRequest;
import com.example.campuserrand.dto.response.AddressResponse;
import com.example.campuserrand.dto.response.OrderResponse;
import com.example.campuserrand.dto.response.PageResponse;
import com.example.campuserrand.dto.response.UserSimpleResponse;
import com.example.campuserrand.entity.*;
import com.example.campuserrand.mapper.*;
import com.example.campuserrand.service.OrderService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class OrderServiceImpl implements OrderService {
    
    private final OrderInfoMapper orderInfoMapper;
    private final OrderAcceptMapper orderAcceptMapper;
    private final UserAddressMapper userAddressMapper;
    private final UserMapper userMapper;
    private final UserWalletMapper userWalletMapper;
    private final FundFlowMapper fundFlowMapper;
    
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    public OrderServiceImpl(OrderInfoMapper orderInfoMapper, OrderAcceptMapper orderAcceptMapper,
                           UserAddressMapper userAddressMapper, UserMapper userMapper,
                           UserWalletMapper userWalletMapper, FundFlowMapper fundFlowMapper) {
        this.orderInfoMapper = orderInfoMapper;
        this.orderAcceptMapper = orderAcceptMapper;
        this.userAddressMapper = userAddressMapper;
        this.userMapper = userMapper;
        this.userWalletMapper = userWalletMapper;
        this.fundFlowMapper = fundFlowMapper;
    }
    
    @Override
    @Transactional
    public Map<String, Object> publishOrder(Long userId, OrderPublishRequest request) {
        LambdaQueryWrapper<UserWallet> walletWrapper = new LambdaQueryWrapper<>();
        walletWrapper.eq(UserWallet::getUserId, userId);
        UserWallet wallet = userWalletMapper.selectOne(walletWrapper);
        if (wallet == null || wallet.getBalance().compareTo(request.getRewardAmount()) < 0) {
            throw new IllegalArgumentException("余额不足，请先充值");
        }
        
        BigDecimal serviceFee = request.getRewardAmount().multiply(new BigDecimal("0.1"));
        BigDecimal actualPay = request.getRewardAmount().add(serviceFee);
        
        OrderInfo order = new OrderInfo();
        order.setOrderType(request.getOrderType());
        order.setOrderStatus(1);
        order.setPayStatus(2);
        order.setPayType(3);
        order.setRewardAmount(request.getRewardAmount());
        order.setTipAmount(request.getTipAmount() != null ? request.getTipAmount() : BigDecimal.ZERO);
        order.setServiceFee(serviceFee);
        order.setActualPay(actualPay);
        order.setOrderRemark(request.getOrderRemark());
        order.setExpectDeliveryTime(LocalDateTime.parse(request.getExpectDeliveryTime(), FORMATTER));
        order.setPublishDate(LocalDateTime.now());
        order.setVersion(1);
        order.setPublisherId(userId);
        order.setReceiveAddressId(request.getReceiveAddressId());
        order.setPickupAddressId(request.getPickupAddressId());
        
        orderInfoMapper.insert(order);
        
        wallet.setBalance(wallet.getBalance().subtract(actualPay));
        wallet.setFrozenAmount(wallet.getFrozenAmount().add(request.getRewardAmount()));
        wallet.setTotalConsume(wallet.getTotalConsume().add(actualPay));
        userWalletMapper.updateById(wallet);
        
        FundFlow flow = new FundFlow();
        flow.setUserId(userId);
        flow.setOrderId(order.getOrderId());
        flow.setFlowType(2);
        flow.setAmount(actualPay.negate());
        flow.setBeforeBalance(wallet.getBalance().add(actualPay));
        flow.setAfterBalance(wallet.getBalance());
        flow.setRemark("支付订单赏金");
        fundFlowMapper.insert(flow);
        
        Map<String, Object> result = new HashMap<>();
        result.put("orderId", order.getOrderId());
        result.put("orderType", order.getOrderType());
        result.put("orderStatus", order.getOrderStatus());
        result.put("rewardAmount", order.getRewardAmount());
        result.put("publishDate", order.getPublishDate().format(FORMATTER));
        
        return result;
    }
    
    @Override
    public PageResponse<OrderResponse> getOrderList(Long userId, Integer status, Integer page, Integer size) {
        Page<OrderInfo> pageParam = new Page<>(page != null ? page : 1, size != null ? size : 10);
        
        LambdaQueryWrapper<OrderInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderInfo::getPublisherId, userId);
        if (status != null) {
            wrapper.eq(OrderInfo::getOrderStatus, status);
        }
        wrapper.orderByDesc(OrderInfo::getPublishDate);
        
        Page<OrderInfo> orderPage = orderInfoMapper.selectPage(pageParam, wrapper);
        
        List<OrderResponse> responseList = orderPage.getRecords().stream()
                .map(this::convertToResponse)
                .toList();
        
        return new PageResponse<>(responseList, orderPage.getTotal(), 
                (int) orderPage.getCurrent(), (int) orderPage.getSize());
    }
    
    @Override
    public PageResponse<OrderResponse> getPendingOrderList(Long userId, Integer page, Integer size) {
        Page<OrderInfo> pageParam = new Page<>(page != null ? page : 1, size != null ? size : 10);
        
        LambdaQueryWrapper<OrderInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderInfo::getOrderStatus, 1);
        wrapper.ne(OrderInfo::getPublisherId, userId);
        wrapper.orderByDesc(OrderInfo::getPublishDate);
        
        Page<OrderInfo> orderPage = orderInfoMapper.selectPage(pageParam, wrapper);
        
        List<OrderResponse> responseList = orderPage.getRecords().stream()
                .map(this::convertToResponse)
                .toList();
        
        return new PageResponse<>(responseList, orderPage.getTotal(), 
                (int) orderPage.getCurrent(), (int) orderPage.getSize());
    }
    
    @Override
    public OrderResponse getOrderDetail(Long userId, Long orderId) {
        OrderInfo order = orderInfoMapper.selectById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        
        if (!order.getPublisherId().equals(userId)) {
            LambdaQueryWrapper<OrderAccept> acceptWrapper = new LambdaQueryWrapper<>();
            acceptWrapper.eq(OrderAccept::getOrderId, orderId);
            acceptWrapper.eq(OrderAccept::getRunnerId, userId);
            OrderAccept accept = orderAcceptMapper.selectOne(acceptWrapper);
            if (accept == null) {
                throw new IllegalArgumentException("无权查看该订单");
            }
        }
        
        return convertToResponse(order);
    }
    
    @Override
    @Transactional
    public Map<String, Object> acceptOrder(Long userId, Long orderId) {
        OrderInfo order = orderInfoMapper.selectById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        
        if (order.getOrderStatus() != 1) {
            throw new IllegalArgumentException("订单状态不允许抢单");
        }
        
        OrderAccept existing = orderAcceptMapper.selectOne(
                new LambdaQueryWrapper<OrderAccept>()
                        .eq(OrderAccept::getOrderId, orderId)
                        .eq(OrderAccept::getRunnerId, userId)
        );
        if (existing != null) {
            throw new IllegalArgumentException("您已经抢过该订单");
        }
        
        OrderAccept accept = new OrderAccept();
        accept.setOrderId(orderId);
        accept.setRunnerId(userId);
        accept.setAcceptStatus(1);
        accept.setIsSelected(0);
        accept.setAcceptTime(LocalDateTime.now());
        
        orderAcceptMapper.insert(accept);
        
        Map<String, Object> result = new HashMap<>();
        result.put("acceptId", accept.getAcceptId());
        result.put("orderId", orderId);
        result.put("acceptStatus", accept.getAcceptStatus());
        result.put("isSelected", accept.getIsSelected());
        
        return result;
    }
    
    @Override
    @Transactional
    public Map<String, Object> selectRunner(Long userId, Long orderId, SelectRunnerRequest request) {
        OrderInfo order = orderInfoMapper.selectById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        
        if (!order.getPublisherId().equals(userId)) {
            throw new IllegalArgumentException("无权操作该订单");
        }
        
        if (order.getOrderStatus() != 1) {
            throw new IllegalArgumentException("订单状态不允许选择骑手");
        }
        
        OrderAccept accept = orderAcceptMapper.selectOne(
                new LambdaQueryWrapper<OrderAccept>()
                        .eq(OrderAccept::getOrderId, orderId)
                        .eq(OrderAccept::getRunnerId, request.getRunnerId())
        );
        if (accept == null) {
            throw new IllegalArgumentException("该骑手未抢此订单");
        }
        
        accept.setIsSelected(1);
        orderAcceptMapper.updateById(accept);
        
        order.setOrderStatus(2);
        order.setAcceptTime(LocalDateTime.now());
        orderInfoMapper.updateById(order);
        
        Map<String, Object> result = new HashMap<>();
        result.put("orderId", orderId);
        result.put("orderStatus", order.getOrderStatus());
        result.put("runnerId", request.getRunnerId());
        
        return result;
    }
    
    @Override
    @Transactional
    public Map<String, Object> pickupOrder(Long userId, Long orderId) {
        OrderInfo order = orderInfoMapper.selectById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        
        if (order.getOrderStatus() != 2) {
            throw new IllegalArgumentException("订单状态不允许确认取件");
        }
        
        OrderAccept accept = orderAcceptMapper.selectOne(
                new LambdaQueryWrapper<OrderAccept>()
                        .eq(OrderAccept::getOrderId, orderId)
                        .eq(OrderAccept::getIsSelected, 1)
        );
        if (accept == null || !accept.getRunnerId().equals(userId)) {
            throw new IllegalArgumentException("您不是该订单的骑手");
        }
        
        order.setOrderStatus(3);
        order.setPickupTime(LocalDateTime.now());
        orderInfoMapper.updateById(order);
        
        accept.setAcceptStatus(2);
        accept.setPickupTime(LocalDateTime.now());
        orderAcceptMapper.updateById(accept);
        
        Map<String, Object> result = new HashMap<>();
        result.put("orderId", orderId);
        result.put("orderStatus", order.getOrderStatus());
        result.put("pickupTime", order.getPickupTime().format(FORMATTER));
        
        return result;
    }
    
    @Override
    @Transactional
    public Map<String, Object> deliverOrder(Long userId, Long orderId) {
        OrderInfo order = orderInfoMapper.selectById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        
        if (order.getOrderStatus() != 3) {
            throw new IllegalArgumentException("订单状态不允许确认送达");
        }
        
        OrderAccept accept = orderAcceptMapper.selectOne(
                new LambdaQueryWrapper<OrderAccept>()
                        .eq(OrderAccept::getOrderId, orderId)
                        .eq(OrderAccept::getIsSelected, 1)
        );
        if (accept == null || !accept.getRunnerId().equals(userId)) {
            throw new IllegalArgumentException("您不是该订单的骑手");
        }
        
        order.setOrderStatus(4);
        order.setDeliveryTime(LocalDateTime.now());
        orderInfoMapper.updateById(order);
        
        accept.setAcceptStatus(3);
        accept.setDeliveryTime(LocalDateTime.now());
        orderAcceptMapper.updateById(accept);
        
        Map<String, Object> result = new HashMap<>();
        result.put("orderId", orderId);
        result.put("orderStatus", order.getOrderStatus());
        result.put("deliveryTime", order.getDeliveryTime().format(FORMATTER));
        
        return result;
    }
    
    @Override
    @Transactional
    public Map<String, Object> completeOrder(Long userId, Long orderId) {
        OrderInfo order = orderInfoMapper.selectById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        
        if (!order.getPublisherId().equals(userId)) {
            throw new IllegalArgumentException("无权操作该订单");
        }
        
        if (order.getOrderStatus() != 4) {
            throw new IllegalArgumentException("订单状态不允许确认完成");
        }
        
        order.setOrderStatus(5);
        order.setCompleteTime(LocalDateTime.now());
        orderInfoMapper.updateById(order);
        
        OrderAccept accept = orderAcceptMapper.selectOne(
                new LambdaQueryWrapper<OrderAccept>()
                        .eq(OrderAccept::getOrderId, orderId)
                        .eq(OrderAccept::getIsSelected, 1)
        );
        
        if (accept != null) {
            UserWallet runnerWallet = userWalletMapper.findByUserId(accept.getRunnerId());
            if (runnerWallet != null) {
                runnerWallet.setBalance(runnerWallet.getBalance().add(order.getRewardAmount()));
                userWalletMapper.updateById(runnerWallet);
                
                FundFlow flow = new FundFlow();
                flow.setUserId(accept.getRunnerId());
                flow.setOrderId(orderId);
                flow.setFlowType(5);
                flow.setAmount(order.getRewardAmount());
                flow.setBeforeBalance(runnerWallet.getBalance().subtract(order.getRewardAmount()));
                flow.setAfterBalance(runnerWallet.getBalance());
                flow.setRemark("骑手结算收入");
                fundFlowMapper.insert(flow);
            }
        }
        
        UserWallet publisherWallet = userWalletMapper.findByUserId(userId);
        if (publisherWallet != null) {
            publisherWallet.setFrozenAmount(publisherWallet.getFrozenAmount().subtract(order.getRewardAmount()));
            userWalletMapper.updateById(publisherWallet);
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("orderId", orderId);
        result.put("orderStatus", order.getOrderStatus());
        result.put("completeTime", order.getCompleteTime().format(FORMATTER));
        
        return result;
    }
    
    @Override
    @Transactional
    public Map<String, Object> cancelOrder(Long userId, Long orderId, String cancelReason) {
        OrderInfo order = orderInfoMapper.selectById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        
        if (!order.getPublisherId().equals(userId)) {
            throw new IllegalArgumentException("无权操作该订单");
        }
        
        if (order.getOrderStatus() != 1) {
            throw new IllegalArgumentException("只有待接单的订单才能取消");
        }
        
        order.setOrderStatus(6);
        order.setCancelTime(LocalDateTime.now());
        order.setCancelReason(cancelReason);
        orderInfoMapper.updateById(order);
        
        UserWallet wallet = userWalletMapper.findByUserId(userId);
        if (wallet != null) {
            wallet.setBalance(wallet.getBalance().add(order.getActualPay()));
            wallet.setFrozenAmount(wallet.getFrozenAmount().subtract(order.getRewardAmount()));
            userWalletMapper.updateById(wallet);
            
            FundFlow flow = new FundFlow();
            flow.setUserId(userId);
            flow.setOrderId(orderId);
            flow.setFlowType(4);
            flow.setAmount(order.getActualPay());
            flow.setBeforeBalance(wallet.getBalance().subtract(order.getActualPay()));
            flow.setAfterBalance(wallet.getBalance());
            flow.setRemark("订单取消退款");
            fundFlowMapper.insert(flow);
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("orderId", orderId);
        result.put("orderStatus", order.getOrderStatus());
        
        return result;
    }
    
    private OrderResponse convertToResponse(OrderInfo order) {
        OrderResponse response = new OrderResponse();
        response.setOrderId(order.getOrderId());
        response.setOrderType(order.getOrderType());
        response.setOrderTypeDesc(getOrderTypeDesc(order.getOrderType()));
        response.setOrderStatus(order.getOrderStatus());
        response.setOrderStatusDesc(getOrderStatusDesc(order.getOrderStatus()));
        response.setPayStatus(order.getPayStatus());
        response.setPayStatusDesc(getPayStatusDesc(order.getPayStatus()));
        response.setRewardAmount(order.getRewardAmount());
        response.setTipAmount(order.getTipAmount());
        response.setServiceFee(order.getServiceFee());
        response.setActualPay(order.getActualPay());
        response.setOrderRemark(order.getOrderRemark());
        response.setExpectDeliveryTime(order.getExpectDeliveryTime() != null ? order.getExpectDeliveryTime().format(FORMATTER) : "");
        response.setPublishDate(order.getPublishDate() != null ? order.getPublishDate().format(FORMATTER) : "");
        
        if (order.getReceiveAddressId() != null) {
            UserAddress addr = userAddressMapper.selectById(order.getReceiveAddressId());
            if (addr != null) {
                response.setReceiveAddress(convertAddress(addr));
            }
        }
        
        if (order.getPickupAddressId() != null) {
            UserAddress addr = userAddressMapper.selectById(order.getPickupAddressId());
            if (addr != null) {
                response.setPickupAddress(convertAddress(addr));
            }
        }
        
        if (order.getPublisherId() != null) {
            User user = userMapper.selectById(order.getPublisherId());
            if (user != null) {
                response.setPublisher(convertUser(user));
            }
        }
        
        OrderAccept accept = orderAcceptMapper.selectOne(
                new LambdaQueryWrapper<OrderAccept>()
                        .eq(OrderAccept::getOrderId, order.getOrderId())
                        .eq(OrderAccept::getIsSelected, 1)
        );
        if (accept != null && accept.getRunnerId() != null) {
            User runner = userMapper.selectById(accept.getRunnerId());
            if (runner != null) {
                response.setRunner(convertUser(runner));
            }
        }
        
        return response;
    }
    
    private AddressResponse convertAddress(UserAddress addr) {
        AddressResponse response = new AddressResponse();
        response.setAddressId(addr.getAddressId());
        response.setAddressType(addr.getAddressType());
        response.setAddressTypeName(addr.getAddressType() == 1 ? "收货地址" : "取餐地址");
        response.setAddress(addr.getAddress());
        response.setDetailAddress(addr.getDetailAddress());
        response.setContactPhone(addr.getContactPhone());
        return response;
    }
    
    private UserSimpleResponse convertUser(User user) {
        UserSimpleResponse response = new UserSimpleResponse();
        response.setUserId(user.getUserId());
        response.setUsername(user.getUsername());
        response.setPhone(user.getPhone());
        response.setAvatar(user.getAvatar());
        return response;
    }
    
    private String getOrderTypeDesc(Integer type) {
        return switch (type) {
            case 1 -> "外卖取送";
            case 2 -> "代取快递";
            case 3 -> "代买商品";
            default -> "未知";
        };
    }
    
    private String getOrderStatusDesc(Integer status) {
        return switch (status) {
            case 1 -> "待接单";
            case 2 -> "已接单";
            case 3 -> "已取餐";
            case 4 -> "已送达";
            case 5 -> "已完成";
            case 6 -> "已取消";
            case 7 -> "已退款";
            default -> "未知";
        };
    }
    
    private String getPayStatusDesc(Integer status) {
        return switch (status) {
            case 1 -> "未付款";
            case 2 -> "已付款";
            case 3 -> "已退款";
            case 4 -> "付款失败";
            default -> "未知";
        };
    }
}