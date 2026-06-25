package com.example.campuserrand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.campuserrand.entity.OrderAccept;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface OrderAcceptMapper extends BaseMapper<OrderAccept> {
    List<OrderAccept> findByOrderId(@Param("orderId") Long orderId);
    List<OrderAccept> findByRunnerId(@Param("runnerId") Long runnerId);
}