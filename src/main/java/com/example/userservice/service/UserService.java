package com.example.userservice.service;

import com.example.userservice.dto.UserRequest;
import com.example.userservice.dto.UserResponse;
import com.example.userservice.mapper.UserMapper;
import com.example.userservice.model.User;
import com.example.userservice.repository.UserRepository;
import com.example.userservice.exception.ExceptionHandler;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;
import java.util.stream.Collectors;

public class UserService {

    private static final Logger logger = LogManager.getLogger(UserService.class);
    private UserRepository userRepository;

    public UserService() {
        this.userRepository = new UserRepository();
    }

    // Создание пользователя
    public UserResponse createUser(UserRequest request) {
        logger.info("Создание пользователя с email: {}", request.getEmail());

        // Проверка: email не должен быть пустым
        if (request.getEmail() == null || request.getEmail().isEmpty()) {
            throw new IllegalArgumentException("Email не может быть пустым");
        }

        // Проверка: возраст должен быть положительным
        if (request.getAge() != null && request.getAge() < 0) {
            throw new IllegalArgumentException("Возраст не может быть отрицательным");
        }

        // Проверка: пользователь с таким email уже существует?
        if (userRepository.findByEmail(request.getEmail()) != null) {
            throw new RuntimeException("Пользователь с email " + request.getEmail() + " уже существует");
        }

        User user = UserMapper.toEntity(request);
        User savedUser = userRepository.save(user);
        return UserMapper.toResponse(savedUser);
    }

    // Получение пользователя по ID
    public UserResponse getUserById(Long id) {
        logger.info("Поиск пользователя с id: {}", id);

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID должен быть положительным числом");
        }

        User user = userRepository.findById(id);
        if (user == null) {
            throw new RuntimeException("Пользователь с id " + id + " не найден");
        }

        return UserMapper.toResponse(user);
    }

    // Получение пользователя по email
    public UserResponse getUserByEmail(String email) {
        logger.info("Поиск пользователя по email: {}", email);

        User user = userRepository.findByEmail(email);
        if (user == null) {
            throw new RuntimeException("Пользователь с email " + email + " не найден");
        }

        return UserMapper.toResponse(user);
    }

    // Получение всех пользователей
    public List<UserResponse> getAllUsers() {
        logger.info("Получение списка всех пользователей");

        List<User> users = userRepository.findAll();
        return users.stream()
                .map(UserMapper::toResponse)
                .collect(Collectors.toList());
    }

    // Обновление пользователя
    public UserResponse updateUser(Long id, UserRequest request) {
        logger.info("Обновление пользователя с id: {}", id);

        User existingUser = userRepository.findById(id);
        if (existingUser == null) {
            throw new RuntimeException("Пользователь с id " + id + " не найден");
        }

        // Если email меняется, проверяем, не занят ли он
        if (!existingUser.getEmail().equals(request.getEmail())) {
            User userWithEmail = userRepository.findByEmail(request.getEmail());
            if (userWithEmail != null && !userWithEmail.getId().equals(id)) {
                throw new RuntimeException("Email " + request.getEmail() + " уже используется другим пользователем");
            }
        }

        UserMapper.updateEntity(existingUser, request);
        User updatedUser = userRepository.update(existingUser);
        return UserMapper.toResponse(updatedUser);
    }

    // Удаление пользователя
    public void deleteUser(Long id) {
        logger.info("Удаление пользователя с id: {}", id);

        User user = userRepository.findById(id);
        if (user == null) {
            throw new RuntimeException("Пользователь с id " + id + " не найден");
        }

        userRepository.delete(user);
    }
}