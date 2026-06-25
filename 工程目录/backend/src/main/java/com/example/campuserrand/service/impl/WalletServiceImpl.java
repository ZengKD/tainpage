package com.example.campuserrand.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.campuserrand.dto.request.RechargeRequest;
import com.example.campuserrand.dto.request.WithdrawRequest;
import com.example.campuserrand.dto.response.PageResponse;
import com.example.campuserrand.dto.response.WalletBalanceResponse;
import com.example.campuserrand.entity.FundFlow;
import com.example.campuserrand.entity.UserWallet;
import com.example.campuserrand.mapper.FundFlowMapper;
import com.example.campuserrand.mapper.UserWalletMapper;
import com.example.campuserrand.service.WalletService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Service
public class WalletServiceImpl implements WalletService {
    
    private final UserWalletMapper userWalletMapper;
    private final FundFlowMapper fundFlowMapper;
    
    public WalletServiceImpl(UserWalletMapper userWalletMapper, FundFlowMapper fundFlowMapper) {
        this.userWalletMapper = userWalletMapper;
        this.fundFlowMapper = fundFlowMapper;
    }
    
    @Override
    public WalletBalanceResponse getBalance(Long userId) {
        LambdaQueryWrapper<UserWallet> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserWallet::getUserId, userId);
        UserWallet wallet = userWalletMapper.selectOne(wrapper);
        if (wallet == null) {
            wallet = new UserWallet();
            wallet.setBalance(BigDecimal.ZERO);
            wallet.setFrozenAmount(BigDecimal.ZERO);
            wallet.setTotalRecharge(BigDecimal.ZERO);
            wallet.setTotalConsume(BigDecimal.ZERO);
        }
        
        WalletBalanceResponse response = new WalletBalanceResponse();
        response.setWalletId(wallet.getWalletId());
        response.setBalance(wallet.getBalance());
        response.setFrozenAmount(wallet.getFrozenAmount());
        response.setTotalRecharge(wallet.getTotalRecharge());
        response.setTotalConsume(wallet.getTotalConsume());
        
        return response;
    }
    
    @Override
    @Transactional
    public Map<String, Object> recharge(Long userId, RechargeRequest request) {
        if (request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("充值金额必须大于0");
        }
        
        LambdaQueryWrapper<UserWallet> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserWallet::getUserId, userId);
        UserWallet wallet = userWalletMapper.selectOne(wrapper);
        if (wallet == null) {
            wallet = new UserWallet();
            wallet.setUserId(userId);
            wallet.setBalance(BigDecimal.ZERO);
            wallet.setFrozenAmount(BigDecimal.ZERO);
            wallet.setTotalRecharge(BigDecimal.ZERO);
            wallet.setTotalConsume(BigDecimal.ZERO);
            userWalletMapper.insert(wallet);
        }
        
        BigDecimal beforeBalance = wallet.getBalance();
        wallet.setBalance(wallet.getBalance().add(request.getAmount()));
        wallet.setTotalRecharge(wallet.getTotalRecharge().add(request.getAmount()));
        userWalletMapper.updateById(wallet);
        
        FundFlow flow = new FundFlow();
        flow.setUserId(userId);
        flow.setFlowType(1);
        flow.setAmount(request.getAmount());
        flow.setBeforeBalance(beforeBalance);
        flow.setAfterBalance(wallet.getBalance());
        flow.setRemark(request.getPayType() == 1 ? "微信充值" : "支付宝充值");
        fundFlowMapper.insert(flow);
        
        Map<String, Object> result = new HashMap<>();
        result.put("walletId", wallet.getWalletId());
        result.put("balance", wallet.getBalance());
        
        return result;
    }
    
    @Override
    @Transactional
    public Map<String, Object> withdraw(Long userId, WithdrawRequest request) {
        if (request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("提现金额必须大于0");
        }
        
        LambdaQueryWrapper<UserWallet> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserWallet::getUserId, userId);
        UserWallet wallet = userWalletMapper.selectOne(wrapper);
        if (wallet == null || wallet.getBalance().compareTo(request.getAmount()) < 0) {
            throw new IllegalArgumentException("余额不足");
        }
        
        BigDecimal beforeBalance = wallet.getBalance();
        wallet.setBalance(wallet.getBalance().subtract(request.getAmount()));
        userWalletMapper.updateById(wallet);
        
        FundFlow flow = new FundFlow();
        flow.setUserId(userId);
        flow.setFlowType(6);
        flow.setAmount(request.getAmount().negate());
        flow.setBeforeBalance(beforeBalance);
        flow.setAfterBalance(wallet.getBalance());
        flow.setRemark(request.getWithdrawType() == 1 ? "微信提现" : "支付宝提现");
        fundFlowMapper.insert(flow);
        
        Map<String, Object> result = new HashMap<>();
        result.put("flowId", flow.getFlowId());
        result.put("amount", request.getAmount());
        
        return result;
    }
    
    @Override
    public PageResponse<FundFlow> getFlowList(Long userId, Integer flowType, Integer page, Integer size) {
        Page<FundFlow> pageParam = new Page<>(page != null ? page : 1, size != null ? size : 10);
        
        LambdaQueryWrapper<FundFlow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FundFlow::getUserId, userId);
        if (flowType != null) {
            wrapper.eq(FundFlow::getFlowType, flowType);
        }
        wrapper.orderByDesc(FundFlow::getCreateTime);
        
        Page<FundFlow> flowPage = fundFlowMapper.selectPage(pageParam, wrapper);
        
        return new PageResponse<>(flowPage.getRecords(), flowPage.getTotal(),
                (int) flowPage.getCurrent(), (int) flowPage.getSize());
    }
}