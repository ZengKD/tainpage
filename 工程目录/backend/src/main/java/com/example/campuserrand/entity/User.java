package com.example.campuserrand.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("user")
public class User {
    @TableId(value = "user_id", type = IdType.AUTO)
    private Long userId;
    
    private String username;
    
    private String loginName;
    
    private String passwordHash;
    
    private String wechatOpenid;
    
    private String phone;
    
    private String avatar;
    
    private Integer creditScore;
    
    private Integer role;
    
    private Integer accountStatus;
    
    private Long schoolId;
    
    private LocalDateTime registerTime;
    
    private LocalDateTime lastLoginTime;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
    
    private Integer isDeleted;
}