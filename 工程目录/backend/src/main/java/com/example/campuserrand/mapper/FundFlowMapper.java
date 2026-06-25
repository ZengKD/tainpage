package com.example.campuserrand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.campuserrand.entity.FundFlow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface FundFlowMapper extends BaseMapper<FundFlow> {
    List<FundFlow> findByUserId(@Param("userId") Long userId);
}