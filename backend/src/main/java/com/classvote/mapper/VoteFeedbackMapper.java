package com.classvote.mapper;

import com.classvote.entity.VoteFeedback;
import com.classvote.dto.VoteFeedbackVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface VoteFeedbackMapper {

    int insert(VoteFeedback row);

    /**
     * @param classId null 表示管理员查看全校
     * @param voteId  可选，按投票筛选
     */
    List<VoteFeedbackVO> listWithVoteAndUser(@Param("classId") Long classId, @Param("voteId") Long voteId);

    List<String> listContentByScope(@Param("classId") Long classId, @Param("limit") int limit);

    int deleteById(@Param("id") Long id);
}
