package com.classvote.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 更新个人信息请求
 */
@Data
public class UpdateUserInfoRequest {

    @NotBlank(message = "姓名不能为空")
    private String name;

    private String avatar;

    private String studentId;
}

