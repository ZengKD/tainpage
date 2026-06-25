package com.example.campuserrand.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("fund_flow")
public class FundFlow {
    @TableId(value = "flow_id", type = IdType.AUTO)
    private Long flowId;
    
    private Long userId;
    
    private Long orderId;
    
    private Integer flowType;
    
    private BigDecimal amount;
    
    private BigDecimal beforeBalance;
    
    private BigDecimal afterBalance;
    
    private String remark;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
    
    private Integer isDeleted;
}