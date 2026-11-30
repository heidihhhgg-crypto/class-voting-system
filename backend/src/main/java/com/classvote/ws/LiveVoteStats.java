package com.classvote.ws;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * WebSocket 推送的实时统计信息
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LiveVoteStats {
    private Long voteId;

    /**
     * 已参与人数（distinct user）
     */
    private Integer votedCount;

    /**
     * 班级学生总人数
     */
    private Integer totalCount;

    /**
     * 实时票数明细：当老师关闭 showRealtime 时可为空列表
     */
    private List<LiveVoteItemCount> itemCounts;

    /**
     * 投票趋势分析（按时间桶聚合）
     */
    private LiveVoteTrend trend;

    /**
     * 异常投票检测结果（时间窗/评比项维度）
     */
    private List<LiveVoteAnomaly> anomalies;
}

