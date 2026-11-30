package com.classvote.mapper;

import com.classvote.entity.Vote;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface VoteMapper {

    Vote findById(@Param("id") Long id);

    List<Vote> listByClassId(@Param("classId") Long classId);

    List<Vote> findAll();

    int updateIsTop(@Param("id") Long id, @Param("isTop") Integer isTop);

    int insert(Vote vote);

    int update(Vote vote);

    int deleteById(@Param("id") Long id);
}

