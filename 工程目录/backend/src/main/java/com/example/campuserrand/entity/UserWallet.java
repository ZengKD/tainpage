package com.example.campuserrand.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("user_wallet")
public class UserWallet {
    @TableId(value = "wallet_id", type = IdType.AUTO)
    private Long walletId;
    
    private Long userId;
    
    private BigDecimal balance;
    
    private BigDecimal frozenAmount;
    
    private BigDecimal totalRecharge;
    
    private BigDecimal totalConsume;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
    
    private Integer isDeleted;
}