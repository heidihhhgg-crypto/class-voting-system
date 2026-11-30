package com.classvote.ws;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 实时票数：每个评比项的当前计数
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LiveVoteItemCount {
    private Long itemId;
    private Long count;
}

