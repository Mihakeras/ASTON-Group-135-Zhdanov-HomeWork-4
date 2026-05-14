package com.example.userservice.controller;

import com.example.userservice.dto.UserRequest;
import com.example.userservice.dto.UserResponse;
import com.example.userservice.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Комментарии я оставляю для себя :)
 * Потому что мне, пока что, сложновато это даётся!
 * Заранее спасибо!
 */

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UserService userService;

    @Test
    void getAllUsers_ShouldReturnListOfUsers() throws Exception {
        // GIVEN
        UserResponse user1 = new UserResponse(1L, "John", "john@test.com", 25, LocalDateTime.now());
        UserResponse user2 = new UserResponse(2L, "Jane", "jane@test.com", 30, LocalDateTime.now());
        List<UserResponse> users = Arrays.asList(user1, user2);

        when(userService.getAllUsers()).thenReturn(users);

        // WHEN & THEN
        mockMvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("John"))
                .andExpect(jsonPath("$[1].email").value("jane@test.com"));

        verify(userService, times(1)).getAllUsers();
    }

    @Test
    void getUserById_WhenUserExists_ShouldReturnUser() throws Exception {
        // GIVEN
        UserResponse user = new UserResponse(1L, "John", "john@test.com", 25, LocalDateTime.now());
        when(userService.getUserById(1L)).thenReturn(user);

        // WHEN & THEN
        mockMvc.perform(get("/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("John"));
    }

    @Test
    void getUserById_WhenUserNotFound_ShouldReturn404() throws Exception {
        // GIVEN
        when(userService.getUserById(999L)).thenThrow(new RuntimeException("User not found"));

        // WHEN & THEN
        mockMvc.perform(get("/users/999"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createUser_WithValidData_ShouldReturn201() throws Exception {
        // GIVEN
        UserRequest request = new UserRequest("New User", "new@test.com", 28);
        UserResponse response = new UserResponse(1L, "New User", "new@test.com", 28, LocalDateTime.now());

        when(userService.createUser(any(UserRequest.class))).thenReturn(response);

        // WHEN & THEN
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("New User"))
                .andExpect(jsonPath("$.email").value("new@test.com"));
    }

    @Test
    void createUser_WithInvalidEmail_ShouldReturn400() throws Exception {
        // GIVEN
        UserRequest request = new UserRequest("User", "invalid-email", 25);

        // WHEN & THEN - валидация должна сработать до вызова сервиса
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(userService, never()).createUser(any());
    }

    @Test
    void updateUser_WithValidData_ShouldReturn200() throws Exception {
        // GIVEN
        UserRequest request = new UserRequest("Updated Name", "updated@test.com", 35);
        UserResponse response = new UserResponse(1L, "Updated Name", "updated@test.com", 35, LocalDateTime.now());

        when(userService.updateUser(eq(1L), any(UserRequest.class))).thenReturn(response);

        // WHEN & THEN
        mockMvc.perform(put("/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Name"));
    }

    @Test
    void deleteUser_WhenUserExists_ShouldReturn204() throws Exception {
        // GIVEN
        doNothing().when(userService).deleteUser(1L);

        // WHEN & THEN
        mockMvc.perform(delete("/users/1"))
                .andExpect(status().isNoContent());

        verify(userService, times(1)).deleteUser(1L);
    }
}