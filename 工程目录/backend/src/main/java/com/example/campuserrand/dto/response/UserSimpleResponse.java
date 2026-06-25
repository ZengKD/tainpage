package com.example.campuserrand.dto.response;

import lombok.Data;

@Data
public class UserSimpleResponse {
    private Long userId;
    private String username;
    private String phone;
    private String avatar;
}