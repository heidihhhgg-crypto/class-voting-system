package com.classvote.mapper;

import com.classvote.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserMapper {

    User findByUsername(@Param("username") String username);

    User findById(@Param("id") Long id);

    List<User> listByClassId(@Param("classId") Long classId);

    int insert(User user);

    int update(User user);

    List<User> listTeachers();

    int countStudentsByClassId(@Param("classId") Long classId);
}

