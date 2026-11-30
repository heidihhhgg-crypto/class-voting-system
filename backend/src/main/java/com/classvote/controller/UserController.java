package com.classvote.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.classvote.common.ApiResponse;
import com.classvote.dto.UpdatePasswordRequest;
import com.classvote.dto.UpdateUserInfoRequest;
import com.classvote.entity.User;
import com.classvote.entity.Vote;
import com.classvote.entity.VoteRecord;
import com.classvote.mapper.VoteMapper;
import com.classvote.mapper.VoteRecordMapper;
import com.classvote.service.UserService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * 个人中心相关接口
 */
@RestController
@RequestMapping("/api/user")
@Validated
public class UserController {

    @Resource
    private UserService userService;

    @Resource
    private VoteRecordMapper voteRecordMapper;

    @Resource
    private VoteMapper voteMapper;

    @PostMapping("/updateInfo")
    public ApiResponse<Void> updateInfo(@RequestBody @Valid UpdateUserInfoRequest req) {
        Long userId = StpUtil.getLoginIdAsLong();
        User user = userService.findById(userId);
        user.setName(req.getName());
        user.setAvatar(req.getAvatar());
        user.setStudentId(req.getStudentId());
        userService.update(user);
        return ApiResponse.success(null);
    }

    @PostMapping("/updatePassword")
    public ApiResponse<Void> updatePassword(@RequestBody @Valid UpdatePasswordRequest req) {
        Long userId = StpUtil.getLoginIdAsLong();
        User user = userService.findById(userId);
        // 明文密码校验与更新（按需求：数据库明文存储）
        if (!req.getOldPassword().equals(user.getPassword())) {
            return ApiResponse.error(400, "原密码错误");
        }
        user.setPassword(req.getNewPassword());
        userService.update(user);
        return ApiResponse.success(null);
    }

    @GetMapping("/myVotes")
    public ApiResponse<PageInfo<VoteRecord>> myVotes(@RequestParam(defaultValue = "1") int pageNum,
                                                     @RequestParam(defaultValue = "10") int pageSize) {
        Long userId = StpUtil.getLoginIdAsLong();
        PageHelper.startPage(pageNum, pageSize);
        List<VoteRecord> records = voteRecordMapper.listByUserId(userId);
        PageInfo<VoteRecord> pageInfo = new PageInfo<>(records);
        // 可按需在前端根据 voteId 再获取投票标题等信息
        return ApiResponse.success(pageInfo);
    }
}

