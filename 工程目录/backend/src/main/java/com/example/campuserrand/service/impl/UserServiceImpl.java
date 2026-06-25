package com.example.campuserrand.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.campuserrand.dto.request.LoginRequest;
import com.example.campuserrand.dto.request.PasswordRequest;
import com.example.campuserrand.dto.request.ProfileRequest;
import com.example.campuserrand.dto.request.RegisterRequest;
import com.example.campuserrand.dto.response.LoginResponse;
import com.example.campuserrand.dto.response.ProfileResponse;
import com.example.campuserrand.entity.School;
import com.example.campuserrand.entity.User;
import com.example.campuserrand.entity.UserWallet;
import com.example.campuserrand.mapper.SchoolMapper;
import com.example.campuserrand.mapper.UserMapper;
import com.example.campuserrand.mapper.UserWalletMapper;
import com.example.campuserrand.service.UserService;
import com.example.campuserrand.util.JwtUtil;
import com.example.campuserrand.util.PasswordUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class UserServiceImpl implements UserService {
    
    private final UserMapper userMapper;
    private final SchoolMapper schoolMapper;
    private final UserWalletMapper userWalletMapper;
    private final PasswordUtil passwordUtil;
    private final JwtUtil jwtUtil;
    
    public UserServiceImpl(UserMapper userMapper, SchoolMapper schoolMapper, 
                          UserWalletMapper userWalletMapper, PasswordUtil passwordUtil, JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.schoolMapper = schoolMapper;
        this.userWalletMapper = userWalletMapper;
        this.passwordUtil = passwordUtil;
        this.jwtUtil = jwtUtil;
    }
    
    private User findByLoginName(String loginName) {
        return userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getLoginName, loginName)
                .eq(User::getIsDeleted, 0));
    }
    
    private User findByPhone(String phone) {
        return userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getPhone, phone)
                .eq(User::getIsDeleted, 0));
    }
    
    @Override
    public LoginResponse login(LoginRequest request) {
        User user = findByLoginName(request.getLoginName());
        if (user == null) {
            user = findByPhone(request.getLoginName());
        }
        
        if (user == null || user.getIsDeleted() != 0 || user.getAccountStatus() != 1) {
            throw new IllegalArgumentException("账号不存在或已被封禁");
        }
        
        if (!passwordUtil.matches(request.getPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("密码错误");
        }
        
        user.setLastLoginTime(LocalDateTime.now());
        userMapper.updateById(user);
        
        LoginResponse response = new LoginResponse();
        response.setUserId(user.getUserId());
        response.setUsername(user.getUsername());
        response.setLoginName(user.getLoginName());
        response.setPhone(user.getPhone());
        response.setAvatar(user.getAvatar());
        response.setRole(user.getRole());
        response.setCreditScore(user.getCreditScore());
        response.setToken(jwtUtil.generateToken(user.getUserId(), user.getUsername()));
        
        return response;
    }
    
    @Override
    @Transactional
    public User register(RegisterRequest request) {
        if (findByLoginName(request.getLoginName()) != null) {
            throw new IllegalArgumentException("登录账号已存在");
        }
        
        if (findByPhone(request.getPhone()) != null) {
            throw new IllegalArgumentException("手机号已被注册");
        }
        
        User user = new User();
        user.setUsername(request.getUsername());
        user.setLoginName(request.getLoginName());
        user.setPasswordHash(passwordUtil.encode(request.getPassword()));
        user.setPhone(request.getPhone());
        user.setSchoolId(request.getSchoolId());
        user.setRole(1);
        user.setCreditScore(100);
        user.setAccountStatus(1);
        user.setRegisterTime(LocalDateTime.now());
        
        userMapper.insert(user);
        
        UserWallet wallet = new UserWallet();
        wallet.setUserId(user.getUserId());
        wallet.setBalance(java.math.BigDecimal.ZERO);
        wallet.setFrozenAmount(java.math.BigDecimal.ZERO);
        wallet.setTotalRecharge(java.math.BigDecimal.ZERO);
        wallet.setTotalConsume(java.math.BigDecimal.ZERO);
        userWalletMapper.insert(wallet);
        
        return user;
    }
    
    @Override
    public ProfileResponse getProfile(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        
        School school = schoolMapper.selectById(user.getSchoolId());
        
        ProfileResponse response = new ProfileResponse();
        response.setUserId(user.getUserId());
        response.setUsername(user.getUsername());
        response.setLoginName(user.getLoginName());
        response.setPhone(user.getPhone());
        response.setAvatar(user.getAvatar());
        response.setRole(user.getRole());
        response.setCreditScore(user.getCreditScore());
        response.setSchoolId(user.getSchoolId());
        response.setSchoolName(school != null ? school.getSchoolName() : "");
        response.setWechatOpenid(user.getWechatOpenid());
        
        return response;
    }
    
    @Override
    public void updateProfile(Long userId, ProfileRequest request) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        
        if (request.getUsername() != null) {
            user.setUsername(request.getUsername());
        }
        if (request.getAvatar() != null) {
            user.setAvatar(request.getAvatar());
        }
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
        }
        
        userMapper.updateById(user);
    }
    
    @Override
    public void updatePassword(Long userId, PasswordRequest request) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        
        if (!passwordUtil.matches(request.getOldPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("原密码错误");
        }
        
        user.setPasswordHash(passwordUtil.encode(request.getNewPassword()));
        userMapper.updateById(user);
    }
    
    @Override
    public void bindWechat(Long userId, String wechatOpenid) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        
        user.setWechatOpenid(wechatOpenid);
        userMapper.updateById(user);
    }
    
    @Override
    public void unbindWechat(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        
        user.setWechatOpenid("");
        userMapper.updateById(user);
    }
    
    @Override
    public User getById(Long userId) {
        return userMapper.selectById(userId);
    }
}