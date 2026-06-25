package com.example.campuserrand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.campuserrand.entity.OrderMsg;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface OrderMsgMapper extends BaseMapper<OrderMsg> {
    List<OrderMsg> findByOrderId(@Param("orderId") Long orderId);
}