package com.classvote.entity;

import lombok.Data;

import java.util.Date;

/**
 * 投票风控日志（用于分析公平性/异常投票）
 */
@Data
public class VoteRiskLog {
    private Long id;
    private Long voteId;
    private Long userId;
    private String tokenHash;
    private String fingerprintHash;
    private Integer riskScore;
    private String reason;
    private Boolean passed;
    private Date createTime;
}

