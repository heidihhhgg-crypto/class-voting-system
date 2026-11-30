package com.classvote.dto;

import lombok.Data;

@Data
public class HonorRankVO {

    private String title;

    private long voteCount;

    private int winCount;
}
