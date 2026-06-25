package com.example.campuserrand.dto.response;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class WalletBalanceResponse {
    private Long walletId;
    private BigDecimal balance;
    private BigDecimal frozenAmount;
    private BigDecimal totalRecharge;
    private BigDecimal totalConsume;
}