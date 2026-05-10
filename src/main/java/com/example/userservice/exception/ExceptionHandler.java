package com.example.userservice.exception;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Комментарии я оставляю для себя :)
 */

public class ExceptionHandler {

    private static final Logger logger = LogManager.getLogger(ExceptionHandler.class);

    @FunctionalInterface
    public interface ExceptionThrowingRunnable {
        void run() throws Exception;
    }

    public static void execute(ExceptionThrowingRunnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException e) {
            System.err.println("❌ Ошибка валидации: " + e.getMessage());
            logger.error("Ошибка валидации: {}", e.getMessage());
        } catch (RuntimeException e) {
            System.err.println("❌ Ошибка: " + e.getMessage());
            logger.error("Runtime ошибка: {}", e.getMessage());
        } catch (Exception e) {
            System.err.println("❌ Непредвиденная ошибка: " + e.getMessage());
            logger.error("Непредвиденная ошибка: ", e);
        }
    }
}