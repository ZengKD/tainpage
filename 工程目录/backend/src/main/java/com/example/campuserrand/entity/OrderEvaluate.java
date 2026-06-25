package com.example.campuserrand.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("order_evaluate")
public class OrderEvaluate {
    @TableId(value = "evaluate_id", type = IdType.AUTO)
    private Long evaluateId;
    
    private Long orderId;
    
    private Long commentatorId;
    
    private Long runnerId;
    
    private Integer starRating;
    
    private String commentContent;
    
    private String evaluateImages;
    
    private LocalDateTime commentDate;
    
    private Integer isAnonymous;
    
    private String replyContent;
    
    private LocalDateTime replyTime;
    
    private Integer status;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
    
    private Integer isDeleted;
}