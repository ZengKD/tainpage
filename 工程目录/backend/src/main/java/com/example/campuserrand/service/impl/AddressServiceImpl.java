package com.example.campuserrand.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.campuserrand.dto.request.AddressRequest;
import com.example.campuserrand.dto.response.AddressResponse;
import com.example.campuserrand.entity.UserAddress;
import com.example.campuserrand.mapper.UserAddressMapper;
import com.example.campuserrand.service.AddressService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AddressServiceImpl implements AddressService {
    
    private final UserAddressMapper userAddressMapper;
    
    public AddressServiceImpl(UserAddressMapper userAddressMapper) {
        this.userAddressMapper = userAddressMapper;
    }
    
    @Override
    public List<AddressResponse> getAddressList(Long userId) {
        LambdaQueryWrapper<UserAddress> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserAddress::getUserId, userId);
        wrapper.orderByDesc(UserAddress::getCreateTime);
        List<UserAddress> addresses = userAddressMapper.selectList(wrapper);
        return addresses.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    public AddressResponse addAddress(Long userId, AddressRequest request) {
        UserAddress address = new UserAddress();
        address.setUserId(userId);
        address.setAddressType(request.getAddressType());
        address.setAddress(request.getAddress());
        address.setDetailAddress(request.getDetailAddress());
        address.setContactPhone(request.getContactPhone());
        address.setIsDefault(request.getIsDefault() != null && request.getIsDefault() == 1 ? 1 : 0);
        address.setRemark(request.getRemark());
        
        if (address.getIsDefault() == 1) {
            clearDefaultAddress(userId);
        }
        
        userAddressMapper.insert(address);
        
        return convertToResponse(address);
    }
    
    @Override
    public void updateAddress(Long userId, Long addressId, AddressRequest request) {
        UserAddress address = userAddressMapper.selectById(addressId);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new IllegalArgumentException("地址不存在");
        }
        
        address.setAddressType(request.getAddressType());
        address.setAddress(request.getAddress());
        address.setDetailAddress(request.getDetailAddress());
        address.setContactPhone(request.getContactPhone());
        
        if (request.getIsDefault() != null && request.getIsDefault() == 1) {
            clearDefaultAddress(userId);
            address.setIsDefault(1);
        } else {
            address.setIsDefault(request.getIsDefault());
        }
        
        address.setRemark(request.getRemark());
        
        userAddressMapper.updateById(address);
    }
    
    @Override
    public void deleteAddress(Long userId, Long addressId) {
        UserAddress address = userAddressMapper.selectById(addressId);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new IllegalArgumentException("地址不存在");
        }
        
        userAddressMapper.deleteById(addressId);
    }
    
    @Override
    @Transactional
    public void setDefaultAddress(Long userId, Long addressId) {
        UserAddress address = userAddressMapper.selectById(addressId);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new IllegalArgumentException("地址不存在");
        }
        
        clearDefaultAddress(userId);
        
        address.setIsDefault(1);
        userAddressMapper.updateById(address);
    }
    
    private void clearDefaultAddress(Long userId) {
        LambdaQueryWrapper<UserAddress> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserAddress::getUserId, userId);
        wrapper.eq(UserAddress::getIsDefault, 1);
        List<UserAddress> addresses = userAddressMapper.selectList(wrapper);
        addresses.forEach(addr -> {
            addr.setIsDefault(0);
            userAddressMapper.updateById(addr);
        });
    }
    
    private AddressResponse convertToResponse(UserAddress address) {
        AddressResponse response = new AddressResponse();
        response.setAddressId(address.getAddressId());
        response.setAddressType(address.getAddressType());
        response.setAddressTypeName(address.getAddressType() == 1 ? "收货地址" : "取餐地址");
        response.setAddress(address.getAddress());
        response.setDetailAddress(address.getDetailAddress());
        response.setContactPhone(address.getContactPhone());
        response.setIsDefault(address.getIsDefault());
        response.setRemark(address.getRemark());
        return response;
    }
}