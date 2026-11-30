package com.classvote.controller;

import com.classvote.common.ApiResponse;
import com.classvote.entity.Notice;
import com.classvote.mapper.NoticeMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * 公告 / 消息查看（学生 / 班主任 / 管理员通用）
 */
@RestController
@RequestMapping("/api/notice")
public class NoticeController {

    @Resource
    private NoticeMapper noticeMapper;

    @GetMapping("/list")
    public ApiResponse<List<Notice>> list() {
        List<Notice> list = noticeMapper.listLatest();
        return ApiResponse.success(list);
    }
}

