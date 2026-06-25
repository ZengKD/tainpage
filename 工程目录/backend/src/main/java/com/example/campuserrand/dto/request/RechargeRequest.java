package com.example.campuserrand.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class RechargeRequest {
    @NotNull(message = "充值金额不能为空")
    private BigDecimal amount;
    
    @NotNull(message = "支付类型不能为空")
    private Integer payType;
}