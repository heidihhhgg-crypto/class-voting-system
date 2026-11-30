package com.classvote.dto;

import lombok.Data;

import java.util.List;

@Data
public class ClassScreenVO {

    private int totalVotes;

    private double avgRate;

    private double maxRate;

    private List<String> trendDates;

    private List<Integer> trendCounts;

    private List<ClassScreenRowVO> participationRows;

    @Data
    public static class ClassScreenRowVO {
        private Long voteId;
        private String title;
        private double rate;
    }
}
