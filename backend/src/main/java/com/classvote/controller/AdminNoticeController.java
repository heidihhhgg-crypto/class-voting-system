package com.classvote.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.classvote.common.ApiResponse;
import com.classvote.entity.Notice;
import com.classvote.entity.User;
import com.classvote.mapper.NoticeMapper;
import com.classvote.mapper.UserMapper;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * 管理员公告管理
 */
@RestController
@RequestMapping("/api/admin/notice")
@Validated
public class AdminNoticeController {

    @Resource
    private NoticeMapper noticeMapper;

    @Resource
    private UserMapper userMapper;

    private void checkAdmin() {
        Long userId = StpUtil.getLoginIdAsLong();
        User user = userMapper.findById(userId);
        if (user == null || user.getRole() != 3) {
            throw new RuntimeException("无管理员权限");
        }
    }

    @PostMapping("/create")
    public ApiResponse<Void> create(@RequestBody @Valid CreateNoticeRequest req) {
        checkAdmin();
        Notice n = new Notice();
        n.setTitle(req.getTitle());
        n.setContent(req.getContent());
        n.setType(1); // 1 系统公告
        noticeMapper.insert(n);
        return ApiResponse.success(null);
    }

    @GetMapping("/list")
    public ApiResponse<List<Notice>> list() {
        checkAdmin();
        List<Notice> list = noticeMapper.listLatest();
        return ApiResponse.success(list);
    }

    @PostMapping("/delete")
    public ApiResponse<Void> delete(@RequestParam Long id) {
        checkAdmin();
        noticeMapper.deleteById(id);
        return ApiResponse.success(null);
    }

    public static class CreateNoticeRequest {
        @NotBlank
        private String title;
        @NotBlank
        private String content;

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getContent() {
            return content;
        }

        public void setContent(String content) {
            this.content = content;
        }
    }
}

