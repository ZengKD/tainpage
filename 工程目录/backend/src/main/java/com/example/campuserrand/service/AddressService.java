package com.example.campuserrand.service;

import com.example.campuserrand.dto.request.AddressRequest;
import com.example.campuserrand.dto.response.AddressResponse;

import java.util.List;

public interface AddressService {
    List<AddressResponse> getAddressList(Long userId);
    AddressResponse addAddress(Long userId, AddressRequest request);
    void updateAddress(Long userId, Long addressId, AddressRequest request);
    void deleteAddress(Long userId, Long addressId);
    void setDefaultAddress(Long userId, Long addressId);
}