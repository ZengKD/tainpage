package com.example.campuserrand.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("order_accept")
public class OrderAccept {
    @TableId(value = "accept_id", type = IdType.AUTO)
    private Long acceptId;
    
    private Long orderId;
    
    private Long runnerId;
    
    private Integer acceptStatus;
    
    private Integer isSelected;
    
    private LocalDateTime acceptTime;
    
    private LocalDateTime pickupTime;
    
    private LocalDateTime deliveryTime;
    
    private String cancelReason;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
    
    private Integer isDeleted;
}