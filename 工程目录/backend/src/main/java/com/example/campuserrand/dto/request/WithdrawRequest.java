package com.example.campuserrand.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class WithdrawRequest {
    @NotNull(message = "提现金额不能为空")
    private BigDecimal amount;
    
    @NotNull(message = "提现方式不能为空")
    private Integer withdrawType;
}