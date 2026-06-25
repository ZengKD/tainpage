package com.example.campuserrand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.campuserrand.entity.OrderEvaluate;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface OrderEvaluateMapper extends BaseMapper<OrderEvaluate> {
    List<OrderEvaluate> findByRunnerId(@Param("runnerId") Long runnerId);
}