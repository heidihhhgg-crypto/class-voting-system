package com.classvote.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Data
public class FeedbackSubmitRequest {

    @NotNull
    private Long voteId;

    @NotBlank
    @Size(max = 300)
    private String content;
}
