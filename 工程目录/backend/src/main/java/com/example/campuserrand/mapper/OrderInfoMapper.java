package com.example.campuserrand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.campuserrand.entity.OrderInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface OrderInfoMapper extends BaseMapper<OrderInfo> {
    List<OrderInfo> findByPublisherId(@Param("publisherId") Long publisherId);
    List<OrderInfo> findByStatus(@Param("status") Integer status);
    
    @Update("UPDATE order_info SET order_status = #{status}, version = version + 1 WHERE order_id = #{orderId} AND version = #{version}")
    int updateStatusWithVersion(@Param("orderId") Long orderId, @Param("status") Integer status, @Param("version") Integer version);
}