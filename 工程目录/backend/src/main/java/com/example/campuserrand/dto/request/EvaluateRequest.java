package com.example.campuserrand.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class EvaluateRequest {
    @NotNull(message = "订单ID不能为空")
    private Long orderId;
    
    @NotNull(message = "星级不能为空")
    private Integer starRating;
    
    private String commentContent;
    
    private String evaluateImages;
    
    private Integer isAnonymous;
}