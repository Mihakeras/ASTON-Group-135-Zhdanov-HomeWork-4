package com.example.userservice;

import com.example.userservice.console.ConsoleUI;
import com.example.userservice.config.HibernateUtil;

/**
 * Комментарии я оставляю для себя :)
 */

public class Main {
    public static void main(String[] args) {
        // Добавляем обработчик для корректного завершения
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Закрываем соединение с БД...");
            HibernateUtil.shutdown();
        }));

        // Запускаем консольный интерфейс
        ConsoleUI console = new ConsoleUI();
        console.start();
    }
}