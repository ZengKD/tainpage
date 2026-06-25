package com.example.campuserrand.dto.response;

import lombok.Data;

@Data
public class LoginResponse {
    private Long userId;
    private String username;
    private String loginName;
    private String phone;
    private String avatar;
    private Integer role;
    private Integer creditScore;
    private String token;
}