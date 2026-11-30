package com.classvote.mapper;

import com.classvote.entity.VoteRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface VoteRecordMapper {

    int insertBatch(@Param("records") List<VoteRecord> records);

    List<VoteRecord> listByVoteId(@Param("voteId") Long voteId);

    int countByVoteId(@Param("voteId") Long voteId);

    int countByVoteIdAndUserId(@Param("voteId") Long voteId, @Param("userId") Long userId);

    List<VoteRecord> listByUserId(@Param("userId") Long userId);

    int countDistinctUserByVoteId(@Param("voteId") Long voteId);
}

