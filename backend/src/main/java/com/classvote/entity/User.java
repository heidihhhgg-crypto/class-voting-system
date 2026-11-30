package com.classvote.entity;

import lombok.Data;

import java.util.Date;

/**
 * 用户实体
 */
@Data
public class User {

    private Long id;

    private String username;

    private String password;

    /**
     * 角色：1学生/2班主任/3管理员
     */
    private Integer role;

    private Long classId;

    private String name;

    private String studentId;

    private String avatar;

    private Date createTime;
}

