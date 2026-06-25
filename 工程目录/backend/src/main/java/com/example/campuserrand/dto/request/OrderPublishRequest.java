package com.example.campuserrand.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderPublishRequest {
    @NotNull(message = "订单类型不能为空")
    private Integer orderType;
    
    @NotNull(message = "跑腿赏金不能为空")
    private BigDecimal rewardAmount;
    
    private BigDecimal tipAmount;
    
    private String orderRemark;
    
    @NotNull(message = "期望送达时间不能为空")
    private String expectDeliveryTime;
    
    @NotNull(message = "收货地址ID不能为空")
    private Long receiveAddressId;
    
    @NotNull(message = "取件地址ID不能为空")
    private Long pickupAddressId;
}