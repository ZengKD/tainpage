package com.example.campuserrand.controller;

import com.example.campuserrand.dto.response.ApiResponse;
import com.example.campuserrand.entity.School;
import com.example.campuserrand.entity.SysDict;
import com.example.campuserrand.mapper.SchoolMapper;
import com.example.campuserrand.mapper.SysDictMapper;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/dict")
public class DictController {
    
    private final SysDictMapper sysDictMapper;
    private final SchoolMapper schoolMapper;
    
    public DictController(SysDictMapper sysDictMapper, SchoolMapper schoolMapper) {
        this.sysDictMapper = sysDictMapper;
        this.schoolMapper = schoolMapper;
    }
    
    @GetMapping("/school")
    public ApiResponse<List<School>> getSchoolList() {
        List<School> schools = schoolMapper.selectList(null);
        return ApiResponse.success("查询成功", schools);
    }
    
    @GetMapping("/order-type")
    public ApiResponse<List<SysDict>> getOrderType() {
        List<SysDict> dicts = sysDictMapper.findByType("order_type");
        return ApiResponse.success("查询成功", dicts);
    }
    
    @GetMapping("/pay-type")
    public ApiResponse<List<SysDict>> getPayType() {
        List<SysDict> dicts = sysDictMapper.findByType("pay_type");
        return ApiResponse.success("查询成功", dicts);
    }
}