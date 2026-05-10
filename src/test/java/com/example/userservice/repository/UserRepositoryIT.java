package com.example.userservice.repository;

import com.example.userservice.config.HibernateUtil;
import com.example.userservice.model.User;
import org.junit.jupiter.api.*;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Комментарии я оставляю для себя :)
 */

/**
 * Интеграционные тесты для UserRepository.
 * Используем Testcontainers для запуска настоящего PostgreSQL в Docker.
 *
 * Важно: Имя класса заканчивается на *IT, чтобы maven-failsafe-plugin
 * запускал их отдельно от обычных юнит-тестов[citation:3]
 */
@Testcontainers
@DisplayName("UserRepository Integration Tests")
class UserRepositoryIT {

    /**
     * Testcontainers автоматически поднимет PostgreSQL контейнер[citation:3]
     * Образ: postgres:15 (используем версию 15)
     */
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15")
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test");

    private static SessionFactory sessionFactory;
    private UserRepository userRepository;
    private Session session;
    private Transaction transaction;

    /**
     * Выполняется 1 раз перед ВСЕМИ тестами в классе.
     * Настраиваем Hibernate на подключение к контейнеру PostgreSQL.
     */
    @BeforeAll
    static void setUpContainer() {
        // Создаём конфигурацию Hibernate для тестового контейнера[citation:1]
        Configuration configuration = new Configuration();

        // Настройки подключения к Testcontainers PostgreSQL
        configuration.setProperty("hibernate.connection.driver_class", "org.postgresql.Driver");
        configuration.setProperty("hibernate.connection.url", postgres.getJdbcUrl());
        configuration.setProperty("hibernate.connection.username", postgres.getUsername());
        configuration.setProperty("hibernate.connection.password", postgres.getPassword());

        // Диалект PostgreSQL
        configuration.setProperty("hibernate.dialect", "org.hibernate.dialect.PostgreSQL10Dialect");

        // Автоматическое создание таблиц (для тестов используем create-drop)
        configuration.setProperty("hibernate.hbm2ddl.auto", "create-drop");

        // Показывать SQL (полезно для отладки)
        configuration.setProperty("hibernate.show_sql", "true");
        configuration.setProperty("hibernate.format_sql", "true");

        // Добавляем наш Entity класс
        configuration.addAnnotatedClass(User.class);

        // Создаём SessionFactory
        sessionFactory = configuration.buildSessionFactory();
    }

    /**
     * Выполняется ПЕРЕД каждым тестом.
     * Создаём сессию и начинаем транзакцию.
     */
    @BeforeEach
    void setUp() {
        userRepository = new UserRepository();
        session = sessionFactory.openSession();
        transaction = session.beginTransaction();
    }

    /**
     * Выполняется ПОСЛЕ каждого теста.
     * Откатываем транзакцию, чтобы тесты не влияли друг на друга.
     */
    @AfterEach
    void tearDown() {
        if (transaction != null && transaction.isActive()) {
            transaction.rollback();  // Откатываем изменения
        }
        if (session != null && session.isOpen()) {
            session.close();
        }

        // Очищаем таблицу после каждого теста
        try (Session cleanSession = sessionFactory.openSession()) {
            Transaction cleanTx = cleanSession.beginTransaction();
            cleanSession.createNativeQuery("TRUNCATE TABLE users RESTART IDENTITY").executeUpdate();
            cleanTx.commit();
        }
    }

    /**
     * Выполняется 1 раз ПОСЛЕ всех тестов.
     * Закрываем SessionFactory.
     */
    @AfterAll
    static void tearDownContainer() {
        if (sessionFactory != null) {
            sessionFactory.close();
        }
    }

    // Вспомогательный метод для создания тестового пользователя в БД
    private User createTestUserInDb(User user) {
        Transaction tx = session.beginTransaction();
        session.save(user);
        session.flush();  // Принудительно выполняем INSERT, чтобы получить ID
        tx.commit();
        return user;
    }

    //ТЕСТЫ МЕТОДОВ РЕПОЗИТОРИЯ

    @Test
    @DisplayName("save - должен сохранить пользователя в БД")
    void save_ShouldPersistUser() {
        // GIVEN
        User user = new User("John Doe", "john@example.com", 30);
        user.setCreatedAt(LocalDateTime.now());

        // WHEN
        User savedUser = userRepository.save(user);

        // THEN: проверяем, что пользователь сохранился
        assertNotNull(savedUser);
        assertNotNull(savedUser.getId(), "ID должен сгенерироваться автоматически");
        assertEquals("john@example.com", savedUser.getEmail());

        // Дополнительная проверка: читаем пользователя напрямую из сессии
        User fromDb = session.get(User.class, savedUser.getId());
        assertNotNull(fromDb);
        assertEquals("john@example.com", fromDb.getEmail());
    }

    @Test
    @DisplayName("findById - должен найти существующего пользователя")
    void findById_WhenUserExists_ShouldReturnUser() {
        // GIVEN: создаём и сохраняем пользователя
        User user = new User("Jane Doe", "jane@example.com", 25);
        user.setCreatedAt(LocalDateTime.now());
        User savedUser = createTestUserInDb(user);

        // WHEN
        User found = userRepository.findById(savedUser.getId());

        // THEN
        assertNotNull(found);
        assertEquals(savedUser.getId(), found.getId());
        assertEquals("jane@example.com", found.getEmail());
        assertEquals("Jane Doe", found.getName());
    }

    @Test
    @DisplayName("findById - когда пользователь не существует - должен вернуть null")
    void findById_WhenUserDoesNotExist_ShouldReturnNull() {
        // WHEN
        User found = userRepository.findById(999L);

        // THEN
        assertNull(found);
    }

    @Test
    @DisplayName("findByEmail - должен найти пользователя по email")
    void findByEmail_WhenEmailExists_ShouldReturnUser() {
        // GIVEN
        User user = new User("Alice", "alice@example.com", 28);
        user.setCreatedAt(LocalDateTime.now());
        createTestUserInDb(user);

        // WHEN
        User found = userRepository.findByEmail("alice@example.com");

        // THEN
        assertNotNull(found);
        assertEquals("alice@example.com", found.getEmail());
        assertEquals("Alice", found.getName());
    }

    @Test
    @DisplayName("findByEmail - когда email не существует - должен вернуть null")
    void findByEmail_WhenEmailDoesNotExist_ShouldReturnNull() {
        // WHEN
        User found = userRepository.findByEmail("nonexistent@example.com");

        // THEN
        assertNull(found);
    }

    @Test
    @DisplayName("findAll - должен вернуть всех пользователей")
    void findAll_ShouldReturnAllUsers() {
        // GIVEN: создаём несколько пользователей
        User user1 = new User("User One", "one@example.com", 20);
        user1.setCreatedAt(LocalDateTime.now());
        User user2 = new User("User Two", "two@example.com", 25);
        user2.setCreatedAt(LocalDateTime.now());

        createTestUserInDb(user1);
        createTestUserInDb(user2);

        // WHEN
        List<User> users = userRepository.findAll();

        // THEN
        assertNotNull(users);
        assertEquals(2, users.size());
        assertTrue(users.stream().anyMatch(u -> "one@example.com".equals(u.getEmail())));
        assertTrue(users.stream().anyMatch(u -> "two@example.com".equals(u.getEmail())));
    }

    @Test
    @DisplayName("findAll - когда пользователей нет - должен вернуть пустой список")
    void findAll_WhenNoUsers_ShouldReturnEmptyList() {
        // WHEN
        List<User> users = userRepository.findAll();

        // THEN
        assertNotNull(users);
        assertTrue(users.isEmpty());
    }

    @Test
    @DisplayName("update - должен обновить существующего пользователя")
    void update_ShouldModifyExistingUser() {
        // GIVEN: создаём пользователя
        User user = new User("Old Name", "old@example.com", 20);
        user.setCreatedAt(LocalDateTime.now());
        User savedUser = createTestUserInDb(user);

        // WHEN: обновляем данные
        savedUser.setName("New Name");
        savedUser.setEmail("new@example.com");
        savedUser.setAge(25);

        User updated = userRepository.update(savedUser);

        // THEN
        assertNotNull(updated);
        assertEquals("New Name", updated.getName());
        assertEquals("new@example.com", updated.getEmail());
        assertEquals(25, updated.getAge());

        // Проверяем, что в БД действительно новые данные
        User fromDb = session.get(User.class, savedUser.getId());
        assertEquals("New Name", fromDb.getName());
    }

    @Test
    @DisplayName("delete - должен удалить пользователя")
    void delete_ShouldRemoveUser() {
        // GIVEN: создаём пользователя
        User user = new User("To Delete", "delete@example.com", 99);
        user.setCreatedAt(LocalDateTime.now());
        User savedUser = createTestUserInDb(user);

        // Проверяем, что пользователь есть в БД
        assertNotNull(session.get(User.class, savedUser.getId()));

        // WHEN
        userRepository.delete(savedUser);

        // THEN: пользователя больше нет в БД
        User deleted = session.get(User.class, savedUser.getId());
        assertNull(deleted);
    }

    @Test
    @DisplayName("deleteById - должен удалить пользователя по ID")
    void deleteById_ShouldRemoveUser() {
        // GIVEN
        User user = new User("Delete By ID", "deleteid@example.com", 99);
        user.setCreatedAt(LocalDateTime.now());
        User savedUser = createTestUserInDb(user);

        // WHEN
        userRepository.deleteById(savedUser.getId());

        // THEN
        User deleted = session.get(User.class, savedUser.getId());
        assertNull(deleted);
    }

    @Test
    @DisplayName("save - при дублировании email должен выбросить исключение (проверка уникальности)")
    void save_WhenEmailAlreadyExists_ShouldThrowException() {
        // GIVEN: первый пользователь с email
        User user1 = new User("First", "unique@example.com", 20);
        user1.setCreatedAt(LocalDateTime.now());
        createTestUserInDb(user1);

        // WHEN: пытаемся сохранить второго с таким же email
        User user2 = new User("Second", "unique@example.com", 25);
        user2.setCreatedAt(LocalDateTime.now());

        // THEN: должно выброситься исключение от Hibernate
        assertThrows(Exception.class, () -> {
            userRepository.save(user2);
        });
    }
}