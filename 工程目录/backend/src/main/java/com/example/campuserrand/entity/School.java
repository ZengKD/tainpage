package com.example.campuserrand.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("school")
public class School {
    @TableId(value = "school_id", type = IdType.AUTO)
    private Long schoolId;
    
    private String schoolName;
    
    private String campusName;
    
    private String schoolAddress;
    
    private Integer status;
    
    private Long adminId;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
    
    private Integer isDeleted;
}