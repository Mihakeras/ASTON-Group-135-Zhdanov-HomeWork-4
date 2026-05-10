package com.example.userservice.config;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

/**
 * Комментарии я оставляю для себя :)
 */

public class HibernateUtil {

    private static SessionFactory sessionFactory;

    static {
        try {
            // Загружаем конфигурацию из hibernate.cfg.xml
            sessionFactory = new Configuration()
                    .configure()  // читает hibernate.cfg.xml
                    .buildSessionFactory();
        } catch (Throwable ex) {
            System.err.println("Ошибка инициализации SessionFactory: " + ex);
            throw new ExceptionInInitializerError(ex);
        }
    }

    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }

    public static void shutdown() {
        if (sessionFactory != null) {
            sessionFactory.close();
        }
    }
}