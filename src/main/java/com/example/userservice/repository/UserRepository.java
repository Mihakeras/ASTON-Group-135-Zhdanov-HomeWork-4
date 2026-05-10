package com.example.userservice.repository;

import com.example.userservice.model.User;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import com.example.userservice.config.HibernateUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;

/**
 * Комментарии я оставляю для себя :)
 */

public class UserRepository {

    private static final Logger logger = LogManager.getLogger(UserRepository.class);
    private SessionFactory sessionFactory;

    public UserRepository() {
        this.sessionFactory = HibernateUtil.getSessionFactory();
    }

    // CREATE: Сохранить пользователя
    public User save(User user) {
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();
            session.save(user);  // сохраняем в БД
            transaction.commit();
            logger.info("Пользователь сохранён: {}", user.getEmail());
            return user;
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();  // откатываем при ошибке
            }
            logger.error("Ошибка при сохранении пользователя: {}", e.getMessage());
            throw new RuntimeException("Не удалось сохранить пользователя", e);
        }
    }

    // READ: Найти по ID
    public User findById(Long id) {
        try (Session session = sessionFactory.openSession()) {
            return session.get(User.class, id);
        } catch (Exception e) {
            logger.error("Ошибка при поиске пользователя с id {}: {}", id, e.getMessage());
            throw new RuntimeException("Не удалось найти пользователя", e);
        }
    }

    // READ: Найти по email
    public User findByEmail(String email) {
        try (Session session = sessionFactory.openSession()) {
            String hql = "FROM User WHERE email = :email";
            return session.createQuery(hql, User.class)
                    .setParameter("email", email)
                    .uniqueResult();
        } catch (Exception e) {
            logger.error("Ошибка при поиске по email {}: {}", email, e.getMessage());
            throw new RuntimeException("Не удалось найти пользователя по email", e);
        }
    }

    // READ: Получить всех пользователей
    public List<User> findAll() {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("FROM User", User.class).list();
        } catch (Exception e) {
            logger.error("Ошибка при получении списка пользователей: {}", e.getMessage());
            throw new RuntimeException("Не удалось получить список пользователей", e);
        }
    }

    // UPDATE: Обновить пользователя
    public User update(User user) {
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();
            session.update(user);
            transaction.commit();
            logger.info("Пользователь обновлён: {}", user.getEmail());
            return user;
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            logger.error("Ошибка при обновлении пользователя: {}", e.getMessage());
            throw new RuntimeException("Не удалось обновить пользователя", e);
        }
    }

    // DELETE: Удалить пользователя
    public void delete(User user) {
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();
            session.delete(user);
            transaction.commit();
            logger.info("Пользователь удалён: {}", user.getEmail());
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            logger.error("Ошибка при удалении пользователя: {}", e.getMessage());
            throw new RuntimeException("Не удалось удалить пользователя", e);
        }
    }

    // DELETE: Удалить по ID
    public void deleteById(Long id) {
        User user = findById(id);
        if (user != null) {
            delete(user);
        }
    }
}