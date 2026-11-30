package com.classvote.mapper;

import com.classvote.entity.VoteAiReview;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface VoteAiReviewMapper {

    VoteAiReview findByVoteId(@Param("voteId") Long voteId);

    int insert(VoteAiReview review);

    int updateAiText(@Param("id") Long id, @Param("aiText") String aiText, @Param("model") String model, @Param("updateTime") java.util.Date updateTime);
}

