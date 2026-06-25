package com.example.campuserrand.dto.response;

import lombok.Data;

@Data
public class ProfileResponse {
    private Long userId;
    private String username;
    private String loginName;
    private String phone;
    private String avatar;
    private Integer role;
    private Integer creditScore;
    private Long schoolId;
    private String schoolName;
    private String wechatOpenid;
}