package com.classvote.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.classvote.common.ApiResponse;
import com.classvote.entity.ClassInfo;
import com.classvote.entity.User;
import com.classvote.mapper.ClassInfoMapper;
import com.classvote.mapper.UserMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * 管理员班级管理
 */
@RestController
@RequestMapping("/api/admin/class")
@Validated
public class AdminClassController {

    @Resource
    private ClassInfoMapper classInfoMapper;

    @Resource
    private UserMapper userMapper;

    private void checkAdmin() {
        Long userId = StpUtil.getLoginIdAsLong();
        User user = userMapper.findById(userId);
        if (user == null || user.getRole() != 3) {
            throw new RuntimeException("无管理员权限");
        }
    }

    @GetMapping("/list")
    public ApiResponse<PageInfo<ClassInfo>> list(@RequestParam(defaultValue = "1") int pageNum,
                                                 @RequestParam(defaultValue = "10") int pageSize) {
        checkAdmin();
        PageHelper.startPage(pageNum, pageSize);
        List<ClassInfo> list = classInfoMapper.findAll();
        PageInfo<ClassInfo> pageInfo = new PageInfo<>(list);
        return ApiResponse.success(pageInfo);
    }

    @PostMapping("/create")
    public ApiResponse<Void> create(@RequestBody @Valid CreateClassRequest req) {
        checkAdmin();
        ClassInfo info = new ClassInfo();
        info.setName(req.getName());
        info.setGrade(req.getGrade());
        info.setTeacherId(req.getTeacherId());
        classInfoMapper.insert(info);
        return ApiResponse.success(null);
    }

    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody @Valid UpdateClassRequest req) {
        checkAdmin();
        ClassInfo info = classInfoMapper.findById(req.getId());
        if (info == null) {
            return ApiResponse.error(404, "班级不存在");
        }
        info.setName(req.getName());
        info.setGrade(req.getGrade());
        info.setTeacherId(req.getTeacherId());
        classInfoMapper.update(info);
        return ApiResponse.success(null);
    }

    @PostMapping("/delete")
    public ApiResponse<Void> delete(@RequestParam Long id) {
        checkAdmin();
        classInfoMapper.deleteById(id);
        return ApiResponse.success(null);
    }

    @GetMapping("/teachers")
    public ApiResponse<List<User>> teachers() {
        checkAdmin();
        List<User> list = userMapper.listTeachers();
        return ApiResponse.success(list);
    }

    public static class CreateClassRequest {
        @NotBlank
        private String name;
        private String grade;
        private Long teacherId;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getGrade() {
            return grade;
        }

        public void setGrade(String grade) {
            this.grade = grade;
        }

        public Long getTeacherId() {
            return teacherId;
        }

        public void setTeacherId(Long teacherId) {
            this.teacherId = teacherId;
        }
    }

    public static class UpdateClassRequest extends CreateClassRequest {
        private Long id;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }
    }
}

