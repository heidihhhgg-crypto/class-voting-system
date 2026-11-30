package com.classvote.entity;

import lombok.Data;

import java.util.Date;

/**
 * 学生反馈
 */
@Data
public class VoteFeedback {

    private Long id;

    private Long voteId;

    private Long userId;

    private String content;

    private Date createTime;
}
