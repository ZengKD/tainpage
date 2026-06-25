package com.example.campuserrand.controller;

import com.example.campuserrand.dto.request.AddressRequest;
import com.example.campuserrand.dto.response.AddressResponse;
import com.example.campuserrand.dto.response.ApiResponse;
import com.example.campuserrand.service.AddressService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/address")
public class AddressController {
    
    private final AddressService addressService;
    
    public AddressController(AddressService addressService) {
        this.addressService = addressService;
    }
    
    @GetMapping("/list")
    public ApiResponse<List<AddressResponse>> getAddressList(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<AddressResponse> addresses = addressService.getAddressList(userId);
        return ApiResponse.success("查询成功", addresses);
    }
    
    @PostMapping("/add")
    public ApiResponse<Map<String, Object>> addAddress(HttpServletRequest request, 
                                                        @Valid @RequestBody AddressRequest addressRequest) {
        Long userId = (Long) request.getAttribute("userId");
        AddressResponse response = addressService.addAddress(userId, addressRequest);
        
        return ApiResponse.success("添加成功", Map.of("addressId", response.getAddressId()));
    }
    
    @PutMapping("/{addressId}")
    public ApiResponse<Object> updateAddress(HttpServletRequest request,
                                              @PathVariable Long addressId,
                                              @RequestBody AddressRequest addressRequest) {
        Long userId = (Long) request.getAttribute("userId");
        addressService.updateAddress(userId, addressId, addressRequest);
        return ApiResponse.success("修改成功");
    }
    
    @DeleteMapping("/{addressId}")
    public ApiResponse<Object> deleteAddress(HttpServletRequest request,
                                              @PathVariable Long addressId) {
        Long userId = (Long) request.getAttribute("userId");
        addressService.deleteAddress(userId, addressId);
        return ApiResponse.success("删除成功");
    }
    
    @PutMapping("/{addressId}/default")
    public ApiResponse<Object> setDefaultAddress(HttpServletRequest request,
                                                  @PathVariable Long addressId) {
        Long userId = (Long) request.getAttribute("userId");
        addressService.setDefaultAddress(userId, addressId);
        return ApiResponse.success("设置成功");
    }
}