package com.classvote.mapper;

import com.classvote.entity.VoteRiskLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface VoteRiskLogMapper {
    int insert(VoteRiskLog log);
}

