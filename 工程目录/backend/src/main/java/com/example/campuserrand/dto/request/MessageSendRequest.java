package com.example.campuserrand.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MessageSendRequest {
    @NotNull(message = "订单ID不能为空")
    private Long orderId;
    
    @NotNull(message = "消息类型不能为空")
    private Integer msgType;
    
    private String msgContent;
    
    private String msgImg;
    
    @NotNull(message = "接收人ID不能为空")
    private Long receiverId;
}