package com.example.userservice.controller;

import com.example.userservice.dto.UserRequest;
import com.example.userservice.dto.UserResponse;
import com.example.userservice.service.UserService;

import java.util.List;

/**
 * Комментарии я оставляю для себя :)
 */

public class UserController {

    private UserService userService;

    public UserController() {
        this.userService = new UserService();
    }

    public UserResponse createUser(String name, String email, Integer age) {
        UserRequest request = new UserRequest(name, email, age);
        return userService.createUser(request);
    }

    public UserResponse getUserById(Long id) {
        return userService.getUserById(id);
    }

    public UserResponse getUserByEmail(String email) {
        return userService.getUserByEmail(email);
    }

    public List<UserResponse> getAllUsers() {
        return userService.getAllUsers();
    }

    public UserResponse updateUser(Long id, String name, String email, Integer age) {
        UserRequest request = new UserRequest(name, email, age);
        return userService.updateUser(id, request);
    }

    public void deleteUser(Long id) {
        userService.deleteUser(id);
    }
}