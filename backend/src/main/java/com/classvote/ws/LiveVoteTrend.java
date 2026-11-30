package com.classvote.ws;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 投票趋势（按时间桶聚合）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LiveVoteTrend {
    /**
     * 每个桶的起始时间（毫秒时间戳）
     */
    private List<Long> bucketTimes;

    /**
     * 每个桶的总投票量
     */
    private List<Long> totalCounts;

    /**
     * TopN 评比项的趋势序列
     */
    private List<LiveVoteTrendSeries> itemSeries;
}

