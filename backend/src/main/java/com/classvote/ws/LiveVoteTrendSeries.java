package com.classvote.ws;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 单个评比项的趋势序列
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LiveVoteTrendSeries {
    private Long itemId;
    private String title;
    private List<Long> values;
}

