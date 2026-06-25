package com.example.campuserrand.controller;

import com.example.campuserrand.dto.request.LoginRequest;
import com.example.campuserrand.dto.request.PasswordRequest;
import com.example.campuserrand.dto.request.ProfileRequest;
import com.example.campuserrand.dto.request.RegisterRequest;
import com.example.campuserrand.dto.response.ApiResponse;
import com.example.campuserrand.dto.response.LoginResponse;
import com.example.campuserrand.dto.response.ProfileResponse;
import com.example.campuserrand.entity.User;
import com.example.campuserrand.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/user")
public class UserController {
    
    private final UserService userService;
    
    public UserController(UserService userService) {
        this.userService = userService;
    }
    
    @PostMapping("/register")
    public ApiResponse<Map<String, Object>> register(@Valid @RequestBody RegisterRequest request) {
        User user = userService.register(request);
        
        Map<String, Object> data = new HashMap<>();
        data.put("userId", user.getUserId());
        data.put("username", user.getUsername());
        data.put("loginName", user.getLoginName());
        data.put("phone", user.getPhone());
        data.put("schoolId", user.getSchoolId());
        data.put("role", user.getRole());
        data.put("creditScore", user.getCreditScore());
        
        return ApiResponse.success("注册成功", data);
    }
    
    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = userService.login(request);
        return ApiResponse.success("登录成功", response);
    }
    
    @PostMapping("/logout")
    public ApiResponse<Object> logout(HttpServletRequest request) {
        return ApiResponse.success("退出成功");
    }
    
    @GetMapping("/profile")
    public ApiResponse<ProfileResponse> getProfile(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        ProfileResponse response = userService.getProfile(userId);
        return ApiResponse.success("查询成功", response);
    }
    
    @PutMapping("/profile")
    public ApiResponse<Object> updateProfile(HttpServletRequest request, 
                                              @RequestBody ProfileRequest profileRequest) {
        Long userId = (Long) request.getAttribute("userId");
        userService.updateProfile(userId, profileRequest);
        return ApiResponse.success("修改成功");
    }
    
    @PutMapping("/password")
    public ApiResponse<Object> updatePassword(HttpServletRequest request, 
                                              @Valid @RequestBody PasswordRequest passwordRequest) {
        Long userId = (Long) request.getAttribute("userId");
        userService.updatePassword(userId, passwordRequest);
        return ApiResponse.success("密码修改成功");
    }
    
    @PostMapping("/bind-wechat")
    public ApiResponse<Object> bindWechat(HttpServletRequest request, 
                                           @RequestBody Map<String, String> body) {
        Long userId = (Long) request.getAttribute("userId");
        String wechatOpenid = body.get("wechatOpenid");
        userService.bindWechat(userId, wechatOpenid);
        return ApiResponse.success("绑定成功");
    }
    
    @PostMapping("/unbind-wechat")
    public ApiResponse<Object> unbindWechat(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        userService.unbindWechat(userId);
        return ApiResponse.success("解绑成功");
    }
    
    @GetMapping("/credit")
    public ApiResponse<Map<String, Object>> getCredit(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        User user = userService.getById(userId);
        
        Map<String, Object> data = new HashMap<>();
        data.put("creditScore", user.getCreditScore());
        data.put("records", java.util.Collections.emptyList());
        
        return ApiResponse.success("查询成功", data);
    }
}