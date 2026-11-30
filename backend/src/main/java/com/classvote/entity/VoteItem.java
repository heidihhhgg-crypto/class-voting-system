package com.classvote.entity;

import lombok.Data;

import java.util.Date;

/**
 * 评比项实体
 */
@Data
public class VoteItem {

    private Long id;

    private Long voteId;

    private String title;

    private String description;

    private String coverUrl;

    private Integer orderNo;

    private Integer status;

    private Date createTime;
}

