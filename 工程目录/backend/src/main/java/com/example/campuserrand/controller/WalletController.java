package com.example.campuserrand.controller;

import com.example.campuserrand.dto.request.RechargeRequest;
import com.example.campuserrand.dto.request.WithdrawRequest;
import com.example.campuserrand.dto.response.ApiResponse;
import com.example.campuserrand.dto.response.PageResponse;
import com.example.campuserrand.dto.response.WalletBalanceResponse;
import com.example.campuserrand.entity.FundFlow;
import com.example.campuserrand.service.WalletService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/wallet")
public class WalletController {
    
    private final WalletService walletService;
    
    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }
    
    @GetMapping("/balance")
    public ApiResponse<WalletBalanceResponse> getBalance(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        WalletBalanceResponse response = walletService.getBalance(userId);
        return ApiResponse.success("查询成功", response);
    }
    
    @PostMapping("/recharge")
    public ApiResponse<Map<String, Object>> recharge(HttpServletRequest request,
                                                     @Valid @RequestBody RechargeRequest rechargeRequest) {
        Long userId = (Long) request.getAttribute("userId");
        Map<String, Object> result = walletService.recharge(userId, rechargeRequest);
        return ApiResponse.success("充值成功", result);
    }
    
    @PostMapping("/withdraw")
    public ApiResponse<Map<String, Object>> withdraw(HttpServletRequest request,
                                                     @Valid @RequestBody WithdrawRequest withdrawRequest) {
        Long userId = (Long) request.getAttribute("userId");
        Map<String, Object> result = walletService.withdraw(userId, withdrawRequest);
        return ApiResponse.success("提现申请已提交", result);
    }
    
    @GetMapping("/flow")
    public ApiResponse<PageResponse<FundFlow>> getFlowList(HttpServletRequest request,
                                                           @RequestParam(required = false) Integer flowType,
                                                           @RequestParam(defaultValue = "1") Integer page,
                                                           @RequestParam(defaultValue = "10") Integer size) {
        Long userId = (Long) request.getAttribute("userId");
        PageResponse<FundFlow> response = walletService.getFlowList(userId, flowType, page, size);
        return ApiResponse.success("查询成功", response);
    }
}