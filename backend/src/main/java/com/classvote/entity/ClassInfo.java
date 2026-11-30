package com.classvote.entity;

import lombok.Data;

import java.util.Date;

/**
 * 班级实体
 */
@Data
public class ClassInfo {

    private Long id;

    private String name;

    private String grade;

    private Long teacherId;

    private Date createTime;
}

