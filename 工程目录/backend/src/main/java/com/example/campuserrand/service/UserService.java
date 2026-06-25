package com.example.campuserrand.service;

import com.example.campuserrand.dto.request.LoginRequest;
import com.example.campuserrand.dto.request.PasswordRequest;
import com.example.campuserrand.dto.request.ProfileRequest;
import com.example.campuserrand.dto.request.RegisterRequest;
import com.example.campuserrand.dto.response.LoginResponse;
import com.example.campuserrand.dto.response.ProfileResponse;
import com.example.campuserrand.entity.User;

public interface UserService {
    LoginResponse login(LoginRequest request);
    User register(RegisterRequest request);
    ProfileResponse getProfile(Long userId);
    void updateProfile(Long userId, ProfileRequest request);
    void updatePassword(Long userId, PasswordRequest request);
    void bindWechat(Long userId, String wechatOpenid);
    void unbindWechat(Long userId);
    User getById(Long userId);
}