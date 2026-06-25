package com.example.campuserrand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.campuserrand.entity.SysDict;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SysDictMapper extends BaseMapper<SysDict> {
    List<SysDict> findByType(@Param("dictType") String dictType);
    String findNameByTypeAndCode(@Param("dictType") String dictType, @Param("dictCode") String dictCode);
}