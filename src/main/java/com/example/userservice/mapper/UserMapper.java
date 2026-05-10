package com.example.userservice.mapper;

import com.example.userservice.dto.UserRequest;
import com.example.userservice.dto.UserResponse;
import com.example.userservice.model.User;

/**
 * Комментарии я оставляю для себя :)
 */

public class UserMapper {

    // Превращает Request в Entity (для создания/обновления)
    public static User toEntity(UserRequest request) {
        if (request == null) {
            return null;
        }
        return new User(
                request.getName(),
                request.getEmail(),
                request.getAge()
        );
    }

    // Превращает Entity в Response (для показа пользователю)
    public static UserResponse toResponse(User user) {
        if (user == null) {
            return null;
        }
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getAge(),
                user.getCreatedAt()
        );
    }

    // Обновляет существующего User из Request
    public static void updateEntity(User user, UserRequest request) {
        if (user != null && request != null) {
            user.setName(request.getName());
            user.setEmail(request.getEmail());
            user.setAge(request.getAge());
        }
    }
}