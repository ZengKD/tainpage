package com.example.campuserrand.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AddressRequest {
    @NotNull(message = "地址类型不能为空")
    private Integer addressType;
    
    @NotBlank(message = "地址不能为空")
    private String address;
    
    private String detailAddress;
    
    private String contactPhone;
    
    private Integer isDefault;
    
    private String remark;
}