package com.example.userservice.dto;

/**
 * Комментарии я оставляю для себя :)
 */

// То, что приходит от пользователя при создании/обновлении
public class UserRequest {
    private String name;
    private String email;
    private Integer age;

    // Конструкторы
    public UserRequest() {}

    public UserRequest(String name, String email, Integer age) {
        this.name = name;
        this.email = email;
        this.age = age;
    }

    // Геттеры и сеттеры
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }
}