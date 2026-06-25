package com.example.campuserrand.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sys_notice")
public class SysNotice {
    @TableId(value = "notice_id", type = IdType.AUTO)
    private Long noticeId;
    
    private Long userId;
    
    private Integer noticeType;
    
    private String title;
    
    private String content;
    
    private Integer isRead;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
    
    private Integer isDeleted;
}