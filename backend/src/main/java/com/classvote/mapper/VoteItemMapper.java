package com.classvote.mapper;

import com.classvote.entity.VoteItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface VoteItemMapper {

    List<VoteItem> listByVoteId(@Param("voteId") Long voteId);

    int insert(VoteItem item);

    int update(VoteItem item);

    int deleteById(@Param("id") Long id);

    int deleteByVoteId(@Param("voteId") Long voteId);
}

