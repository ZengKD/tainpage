package com.example.campuserrand.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class OrderResponse {
    private Long orderId;
    private Integer orderType;
    private String orderTypeDesc;
    private Integer orderStatus;
    private String orderStatusDesc;
    private Integer payStatus;
    private String payStatusDesc;
    private BigDecimal rewardAmount;
    private BigDecimal tipAmount;
    private BigDecimal serviceFee;
    private BigDecimal actualPay;
    private String orderRemark;
    private String expectDeliveryTime;
    private String publishDate;
    private AddressResponse receiveAddress;
    private AddressResponse pickupAddress;
    private UserSimpleResponse publisher;
    private UserSimpleResponse runner;
}