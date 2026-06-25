package com.example.campuserrand.dto.request;

import lombok.Data;

@Data
public class CancelOrderRequest {
    private String cancelReason;
}