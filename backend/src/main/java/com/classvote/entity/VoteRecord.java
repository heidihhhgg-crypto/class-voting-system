package com.classvote.entity;

import lombok.Data;

import java.util.Date;

/**
 * 投票记录实体
 */
@Data
public class VoteRecord {

    private Long id;

    private Long voteId;

    private Long itemId;

    private Long userId;

    private Date createTime;
}

