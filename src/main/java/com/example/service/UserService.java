package com.example.service;

import com.example.models.User;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class UserService {

    public User findById(Long userId) {
        User user = new User();
        user.setId(1L);
        user.setName("John Doe");
        return user;
    }
}