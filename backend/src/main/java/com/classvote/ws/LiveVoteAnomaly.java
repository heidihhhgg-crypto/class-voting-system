package com.classvote.ws;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 异常投票检测结果
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LiveVoteAnomaly {
    /**
     * spike / concentration / ...
     */
    private String type;

    private Long itemId;
    private String itemTitle;

    private Long bucketStartTime;
    private Long bucketEndTime;

    /**
     * 风险分（越大越可疑）
     */
    private Integer score;

    private String reason;
}

