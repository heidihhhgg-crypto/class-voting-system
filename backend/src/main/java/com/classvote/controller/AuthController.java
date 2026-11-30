package com.classvote.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.classvote.common.ApiResponse;
import com.classvote.dto.LoginRequest;
import com.classvote.entity.User;
import com.classvote.service.UserService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 认证相关接口
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Resource
    private UserService userService;

    @PostMapping("/login")
    public ApiResponse<Object> login(@Validated @RequestBody LoginRequest request) {
        User user = userService.findByUsername(request.getUsername());
        if (user == null) {
            return ApiResponse.error(400, "用户不存在");
        }
        // 明文密码校验（按需求：数据库明文存储）
        if (!request.getPassword().equals(user.getPassword())) {
            return ApiResponse.error(400, "密码错误");
        }
        // Sa-Token 登录
        StpUtil.login(user.getId());
        return ApiResponse.success("登录成功", new Object() {
            public final String token = StpUtil.getTokenValue();
            public final User userInfo = user;
        });
    }

    @GetMapping("/me")
    public ApiResponse<User> me() {
        Long userId = StpUtil.getLoginIdAsLong();
        User user = userService.findById(userId);
        return ApiResponse.success(user);
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout() {
        StpUtil.logout();
        return ApiResponse.success(null);
    }
}

