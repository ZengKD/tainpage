package com.example.campuserrand.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("report")
public class Report {
    @TableId(value = "report_id", type = IdType.AUTO)
    private Long reportId;
    
    private Long reporterId;
    
    private Integer targetType;
    
    private Long targetId;
    
    private String reportReason;
    
    private Integer handleStatus;
    
    private String handleResult;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
    
    private Integer isDeleted;
}