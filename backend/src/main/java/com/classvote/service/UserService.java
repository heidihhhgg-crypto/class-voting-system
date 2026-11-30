package com.classvote.service;

import com.classvote.entity.User;

public interface UserService {

    User findByUsername(String username);

    User findById(Long id);

    void createStudent(User user);

    void update(User user);
}

