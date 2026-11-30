package com.classvote.mapper;

import com.classvote.entity.ClassInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ClassInfoMapper {

    ClassInfo findById(@Param("id") Long id);

    List<ClassInfo> findAll();

    int insert(ClassInfo classInfo);

    int update(ClassInfo classInfo);

    int deleteById(@Param("id") Long id);
}

