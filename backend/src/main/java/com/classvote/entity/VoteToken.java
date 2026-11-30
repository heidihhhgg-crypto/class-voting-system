package com.classvote.entity;

import lombok.Data;

import java.util.Date;

/**
 * 投票匿名令牌（单次使用）：
 * 用于防止刷票脚本重放/批量提交，并结合行为指纹触发动态验证码。
 */
@Data
public class VoteToken {
    private Long id;
    private Long voteId;
    private Long userId;

    /**
     * SHA-256(token) 十六进制
     */
    private String tokenHash;

    /**
     * 行为指纹哈希（前端计算后上报，SHA-256 十六进制）
     */
    private String fingerprintHash;

    private String captchaQuestion;
    private String captchaAnswerHash;
    private Date captchaExpiresAt;

    private Date expiresAt;
    private Date usedAt;
    private Date createTime;
}

