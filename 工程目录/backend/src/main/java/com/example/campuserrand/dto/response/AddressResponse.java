package com.example.campuserrand.dto.response;

import lombok.Data;

@Data
public class AddressResponse {
    private Long addressId;
    private Integer addressType;
    private String addressTypeName;
    private String address;
    private String detailAddress;
    private String contactPhone;
    private Integer isDefault;
    private String remark;
}