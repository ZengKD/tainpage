package com.example.campuserrand.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("order_msg")
public class OrderMsg {
    @TableId(value = "msg_id", type = IdType.AUTO)
    private Long msgId;
    
    private Integer msgType;
    
    private String msgContent;
    
    private String msgImg;
    
    private Integer isRead;
    
    private LocalDateTime sendTime;
    
    private Long orderId;
    
    private Long senderId;
    
    private Long receiverId;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
    
    private Integer isDeleted;
}