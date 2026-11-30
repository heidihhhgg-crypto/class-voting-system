package com.classvote.entity;

import lombok.Data;

import java.util.Date;

/**
 * 系统公告 / 通知
 */
@Data
public class Notice {

    private Long id;

    /**
     * 标题，如“本周完成班干部评选”
     */
    private String title;

    /**
     * 内容详情
     */
    private String content;

    /**
     * 通知类型：1系统公告/2投票消息
     */
    private Integer type;

    /**
     * 创建时间
     */
    private Date createTime;
}

