package com.example.campuserrand.service;

import com.example.campuserrand.dto.request.RechargeRequest;
import com.example.campuserrand.dto.request.WithdrawRequest;
import com.example.campuserrand.dto.response.PageResponse;
import com.example.campuserrand.dto.response.WalletBalanceResponse;
import com.example.campuserrand.entity.FundFlow;

import java.util.Map;

public interface WalletService {
    WalletBalanceResponse getBalance(Long userId);
    Map<String, Object> recharge(Long userId, RechargeRequest request);
    Map<String, Object> withdraw(Long userId, WithdrawRequest request);
    PageResponse<FundFlow> getFlowList(Long userId, Integer flowType, Integer page, Integer size);
}