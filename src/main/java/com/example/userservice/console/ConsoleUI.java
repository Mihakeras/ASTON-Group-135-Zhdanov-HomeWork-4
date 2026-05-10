package com.example.userservice.console;

import com.example.userservice.controller.UserController;
import com.example.userservice.dto.UserResponse;
import com.example.userservice.exception.ExceptionHandler;

import java.util.List;
import java.util.Scanner;

/**
 * Комментарии я оставляю для себя :)
 */

public class ConsoleUI {

    private UserController userController;
    private Scanner scanner;

    public ConsoleUI() {
        this.userController = new UserController();
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        System.out.println("======================================");
        System.out.println("   Добро пожаловать в User Service!");
        System.out.println("======================================");

        while (true) {
            printMenu();
            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    createUser();
                    break;
                case "2":
                    findUserById();
                    break;
                case "3":
                    findUserByEmail();
                    break;
                case "4":
                    showAllUsers();
                    break;
                case "5":
                    updateUser();
                    break;
                case "6":
                    deleteUser();
                    break;
                case "7":
                    System.out.println("До свидания!");
                    return;
                default:
                    System.out.println("Неверный выбор. Попробуйте снова.");
            }
        }
    }

    private void printMenu() {
        System.out.println("\n--- МЕНЮ ---");
        System.out.println("1. Создать пользователя");
        System.out.println("2. Найти пользователя по ID");
        System.out.println("3. Найти пользователя по Email");
        System.out.println("4. Показать всех пользователей");
        System.out.println("5. Обновить пользователя");
        System.out.println("6. Удалить пользователя");
        System.out.println("7. Выход");
        System.out.print("Ваш выбор: ");
    }

    private void createUser() {
        System.out.println("\n--- СОЗДАНИЕ ПОЛЬЗОВАТЕЛЯ ---");
        System.out.print("Введите имя: ");
        String name = scanner.nextLine();
        System.out.print("Введите email: ");
        String email = scanner.nextLine();
        System.out.print("Введите возраст: ");
        Integer age;
        try {
            age = Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            age = null;
        }

        try {
            UserResponse response = userController.createUser(name, email, age);
            System.out.println("✅ Пользователь создан!");
            System.out.println(response);
        } catch (IllegalArgumentException e) {
            System.err.println("❌ Ошибка валидации: " + e.getMessage());
        } catch (RuntimeException e) {
            System.err.println("❌ Ошибка: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("❌ Непредвиденная ошибка: " + e.getMessage());
        }
    }

    private void findUserById() {
        System.out.println("\n--- ПОИСК ПО ID ---");
        System.out.print("Введите ID: ");
        Long id;
        try {
            id = Long.parseLong(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("❌ ID должен быть числом!");
            return;
        }

        ExceptionHandler.execute(() -> {
            UserResponse response = userController.getUserById(id);
            System.out.println("✅ Найден пользователь:");
            System.out.println(response);
        });
    }

    private void findUserByEmail() {
        System.out.println("\n--- ПОИСК ПО EMAIL ---");
        System.out.print("Введите email: ");
        String email = scanner.nextLine();

        ExceptionHandler.execute(() -> {
            UserResponse response = userController.getUserByEmail(email);
            System.out.println("✅ Найден пользователь:");
            System.out.println(response);
        });
    }

    private void showAllUsers() {
        System.out.println("\n--- ВСЕ ПОЛЬЗОВАТЕЛИ ---");

        ExceptionHandler.execute(() -> {
            List<UserResponse> users = userController.getAllUsers();
            if (users.isEmpty()) {
                System.out.println("Пользователей пока нет.");
            } else {
                System.out.println("Найдено пользователей: " + users.size());
                for (UserResponse user : users) {
                    System.out.println("  " + user);
                }
            }
        });
    }

    private void updateUser() {
        System.out.println("\n--- ОБНОВЛЕНИЕ ПОЛЬЗОВАТЕЛЯ ---");
        System.out.print("Введите ID пользователя: ");
        Long id;
        try {
            id = Long.parseLong(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("❌ ID должен быть числом!");
            return;
        }

        System.out.print("Введите новое имя: ");
        String name = scanner.nextLine();
        System.out.print("Введите новый email: ");
        String email = scanner.nextLine();
        System.out.print("Введите новый возраст: ");
        Integer age;
        try {
            age = Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            age = null;
        }

        try {
            UserResponse response = userController.updateUser(id, name, email, age);
            System.out.println("✅ Пользователь обновлён!");
            System.out.println(response);
        } catch (IllegalArgumentException e) {
            System.err.println("❌ Ошибка валидации: " + e.getMessage());
        } catch (RuntimeException e) {
            System.err.println("❌ Ошибка: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("❌ Непредвиденная ошибка: " + e.getMessage());
        }
    }

    private void deleteUser() {
        System.out.println("\n--- УДАЛЕНИЕ ПОЛЬЗОВАТЕЛЯ ---");
        System.out.print("Введите ID пользователя для удаления: ");
        Long id;
        try {
            id = Long.parseLong(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("❌ ID должен быть числом!");
            return;
        }

        ExceptionHandler.execute(() -> {
            userController.deleteUser(id);
            System.out.println("✅ Пользователь с ID " + id + " удалён!");
        });
    }
}