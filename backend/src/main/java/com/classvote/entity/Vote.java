package com.classvote.entity;

import lombok.Data;

import java.util.Date;

/**
 * 投票实体
 */
@Data
public class Vote {

    private Long id;

    private String title;

    /**
     * 1 单选 2 多选
     */
    private Integer type;

    private Date startTime;

    private Date endTime;

    // 是否匿名
    private Boolean isAnonymous;

    // 是否允许重复投票
    private Boolean allowRepeat;

    // 是否显示实时票数
    private Boolean showRealtime;

    // 是否需要评比项审核
    private Boolean needItemAudit;

    private Long classId;

    private Long createBy;

    /**
     * 0未开始/1进行中/2已结束
     */
    private Integer status;

    // 是否置顶
    private Boolean isTop;

    private String description;

    private Date createTime;
}

