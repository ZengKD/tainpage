package com.example.campuserrand.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequest {
    @NotBlank(message = "登录账号不能为空")
    private String loginName;
    
    @NotBlank(message = "密码不能为空")
    private String password;
}