package com.example.campuserrand.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("order_info")
public class OrderInfo {
    @TableId(value = "order_id", type = IdType.AUTO)
    private Long orderId;
    
    private Integer orderType;
    
    private Integer orderStatus;
    
    private Integer payStatus;
    
    private Integer payType;
    
    private BigDecimal rewardAmount;
    
    private BigDecimal tipAmount;
    
    private BigDecimal serviceFee;
    
    private BigDecimal actualPay;
    
    private String orderRemark;
    
    private LocalDateTime expectDeliveryTime;
    
    private LocalDateTime publishDate;
    
    private LocalDateTime acceptTime;
    
    private LocalDateTime pickupTime;
    
    private LocalDateTime deliveryTime;
    
    private LocalDateTime completeTime;
    
    private LocalDateTime cancelTime;
    
    private String cancelReason;
    
    private LocalDateTime refundTime;
    
    private String refundReason;
    
    private Integer abnormalFlag;
    
    private Integer version;
    
    private Long publisherId;
    
    private Long receiveAddressId;
    
    private Long pickupAddressId;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
    
    private Integer isDeleted;
}