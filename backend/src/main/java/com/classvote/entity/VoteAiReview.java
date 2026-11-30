package com.classvote.entity;

import lombok.Data;

import java.util.Date;

/**
 * AI点评缓存
 */
@Data
public class VoteAiReview {
    private Long id;
    private Long voteId;
    private Long userId;
    private String aiText;
    private String model;
    private Date createTime;
    private Date updateTime;
}

