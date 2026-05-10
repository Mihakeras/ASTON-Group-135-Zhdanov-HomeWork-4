package com.example.userservice.service;

import com.example.userservice.dto.UserRequest;
import com.example.userservice.dto.UserResponse;
import com.example.userservice.mapper.UserMapper;
import com.example.userservice.model.User;
import com.example.userservice.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Комментарии я оставляю для себя :)
 */

/**
 * Юнит-тесты для UserService.
 * Используем Mockito для изоляции от реальной базы данных.
 *
 * Аннотация @ExtendWith(MockitoExtension.class) подключает поддержку Mockito к JUnit 5[citation:4]
 * @Mock — создаёт фейковый объект зависимости[citation:6]
 * @InjectMocks — внедряет моки в тестируемый класс (автоматически вызывает конструктор)
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("UserService Unit Tests")
class UserServiceTest {

    /**
     * Создаём фейковый (mock) репозиторий.
     * Этот объект НЕ работает с реальной базой данных.
     * Мы сами решаем, что он должен возвращать при вызовах.
     */
    @Mock
    private UserRepository userRepository;

    /**
     * Тестируемый сервис.
     * Mockito автоматически вставит (инжектит) userRepository (который @Mock)
     * в этот объект через конструктор.
     */
    @InjectMocks
    private UserService userService;

    // Тестовые данные (будем переиспользовать)
    private User testUser;
    private UserRequest testRequest;
    private UserResponse testResponse;

    /**
     * Метод, который выполняется ПЕРЕД каждым тестом.
     * Инициализируем тестовые данные.
     */
    @BeforeEach
    void setUp() {
        testUser = new User("Test User", "test@example.com", 25);
        testUser.setId(1L);
        testUser.setCreatedAt(LocalDateTime.now());

        testRequest = new UserRequest("Test User", "test@example.com", 25);

        testResponse = new UserResponse(1L, "Test User", "test@example.com",
                25, testUser.getCreatedAt());
    }

    // ТЕСТЫ ДЛЯ createUser()

    @Test
    @DisplayName("Создание пользователя - успешный сценарий")
    void createUser_Success_ShouldReturnUserResponse() {
        // GIVEN (подготовка данных)
        // Настраиваем mock репозитория:
        // когда вызовут findByEmail("test@example.com") → вернуть null (пользователь не существует)
        when(userRepository.findByEmail("test@example.com")).thenReturn(null);
        // когда вызовут save(любой User) → вернуть testUser
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // WHEN (выполнение действия)
        UserResponse result = userService.createUser(testRequest);

        // THEN (проверка результата)
        assertNotNull(result, "Результат не должен быть null");
        assertEquals("test@example.com", result.getEmail(), "Email должен совпадать");
        assertEquals("Test User", result.getName(), "Имя должно совпадать");
        assertEquals(25, result.getAge(), "Возраст должен совпадать");

        // Проверяем, что метод save был вызван ровно 1 раз
        verify(userRepository, times(1)).save(any(User.class));
        // Проверяем, что findByEmail был вызван с правильным аргументом
        verify(userRepository, times(1)).findByEmail("test@example.com");
    }

    @Test
    @DisplayName("Создание пользователя - email уже существует - должно выбросить исключение")
    void createUser_EmailAlreadyExists_ShouldThrowException() {
        // GIVEN: при поиске по email возвращаем существующего пользователя
        when(userRepository.findByEmail("test@example.com")).thenReturn(testUser);

        // WHEN & THEN: ожидаем, что метод createUser выбросит исключение
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            userService.createUser(testRequest);
        });

        assertEquals("Пользователь с email test@example.com уже существует",
                exception.getMessage());

        // verify: метод save НЕ должен вызываться, т.к. вылетело исключение
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Создание пользователя - пустой email - должно выбросить исключение")
    void createUser_EmptyEmail_ShouldThrowException() {
        // GIVEN: создаём запрос с пустым email
        UserRequest invalidRequest = new UserRequest("Test", "", 25);

        // WHEN & THEN
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            userService.createUser(invalidRequest);
        });

        assertEquals("Email не может быть пустым", exception.getMessage());
        // save не должен вызываться
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Создание пользователя - отрицательный возраст - должно выбросить исключение")
    void createUser_NegativeAge_ShouldThrowException() {
        // GIVEN: создаём запрос с отрицательным возрастом
        UserRequest invalidRequest = new UserRequest("Test", "test@mail.com", -5);

        // WHEN & THEN
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            userService.createUser(invalidRequest);
        });

        assertEquals("Возраст не может быть отрицательным", exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }

    //ТЕСТЫ ДЛЯ getUserById()

    @Test
    @DisplayName("Поиск пользователя по ID - успешный сценарий")
    void getUserById_UserExists_ShouldReturnUserResponse() {
        // GIVEN: репозиторий вернёт пользователя при запросе
        when(userRepository.findById(1L)).thenReturn(testUser);

        // WHEN
        UserResponse result = userService.getUserById(1L);

        // THEN
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("test@example.com", result.getEmail());

        verify(userRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Поиск пользователя по ID - пользователь не найден - должно выбросить исключение")
    void getUserById_UserNotFound_ShouldThrowException() {
        // GIVEN: репозиторий возвращает null (пользователь не найден)
        when(userRepository.findById(999L)).thenReturn(null);

        // WHEN & THEN
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            userService.getUserById(999L);
        });

        assertEquals("Пользователь с id 999 не найден", exception.getMessage());
    }

    @Test
    @DisplayName("Поиск пользователя по ID - невалидный ID (null) - должно выбросить исключение")
    void getUserById_NullId_ShouldThrowException() {
        // WHEN & THEN
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            userService.getUserById(null);
        });

        assertEquals("ID должен быть положительным числом", exception.getMessage());
        verify(userRepository, never()).findById(any());
    }

    @Test
    @DisplayName("Поиск пользователя по ID - невалидный ID (0 или отрицательный) - должно выбросить исключение")
    void getUserById_InvalidId_ShouldThrowException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            userService.getUserById(0L);
        });

        assertEquals("ID должен быть положительным числом", exception.getMessage());
    }

    //ТЕСТЫ ДЛЯ getUserByEmail()

    @Test
    @DisplayName("Поиск пользователя по email - успешный сценарий")
    void getUserByEmail_UserExists_ShouldReturnUserResponse() {
        // GIVEN
        when(userRepository.findByEmail("test@example.com")).thenReturn(testUser);

        // WHEN
        UserResponse result = userService.getUserByEmail("test@example.com");

        // THEN
        assertNotNull(result);
        assertEquals("test@example.com", result.getEmail());
        verify(userRepository, times(1)).findByEmail("test@example.com");
    }

    @Test
    @DisplayName("Поиск пользователя по email - пользователь не найден - должно выбросить исключение")
    void getUserByEmail_UserNotFound_ShouldThrowException() {
        // GIVEN
        when(userRepository.findByEmail("notfound@example.com")).thenReturn(null);

        // WHEN & THEN
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            userService.getUserByEmail("notfound@example.com");
        });

        assertEquals("Пользователь с email notfound@example.com не найден",
                exception.getMessage());
    }

    //ТЕСТЫ ДЛЯ getAllUsers()

    @Test
    @DisplayName("Получение всех пользователей - успешный сценарий")
    void getAllUsers_ShouldReturnListOfUserResponses() {
        // GIVEN: создаём список из двух пользователей
        User user2 = new User("Second User", "second@example.com", 30);
        user2.setId(2L);
        user2.setCreatedAt(LocalDateTime.now());
        List<User> users = Arrays.asList(testUser, user2);

        when(userRepository.findAll()).thenReturn(users);

        // WHEN
        List<UserResponse> results = userService.getAllUsers();

        // THEN
        assertNotNull(results);
        assertEquals(2, results.size());
        assertEquals("test@example.com", results.get(0).getEmail());
        assertEquals("second@example.com", results.get(1).getEmail());

        verify(userRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Получение всех пользователей - пустой список")
    void getAllUsers_EmptyList_ShouldReturnEmptyList() {
        // GIVEN
        when(userRepository.findAll()).thenReturn(Arrays.asList());

        // WHEN
        List<UserResponse> results = userService.getAllUsers();

        // THEN
        assertNotNull(results);
        assertTrue(results.isEmpty());
    }

    //ТЕСТЫ ДЛЯ updateUser()

    @Test
    @DisplayName("Обновление пользователя - успешный сценарий")
    void updateUser_Success_ShouldReturnUpdatedUser() {
        // GIVEN: создаём запрос с новыми данными
        UserRequest updateRequest = new UserRequest("Updated Name", "updated@example.com", 30);
        User updatedUser = new User("Updated Name", "updated@example.com", 30);
        updatedUser.setId(1L);
        updatedUser.setCreatedAt(testUser.getCreatedAt());

        // Настраиваем моки:
        // 1. findById возвращает существующего пользователя
        when(userRepository.findById(1L)).thenReturn(testUser);
        // 2. findByEmail для нового email возвращает null (не занят)
        when(userRepository.findByEmail("updated@example.com")).thenReturn(null);
        // 3. update возвращает обновлённого пользователя
        when(userRepository.update(any(User.class))).thenReturn(updatedUser);

        // WHEN
        UserResponse result = userService.updateUser(1L, updateRequest);

        // THEN
        assertNotNull(result);
        assertEquals("Updated Name", result.getName());
        assertEquals("updated@example.com", result.getEmail());
        assertEquals(30, result.getAge());

        verify(userRepository, times(1)).update(any(User.class));
    }

    @Test
    @DisplayName("Обновление пользователя - пользователь не найден - исключение")
    void updateUser_UserNotFound_ShouldThrowException() {
        // GIVEN
        when(userRepository.findById(999L)).thenReturn(null);
        UserRequest updateRequest = new UserRequest("Name", "email@test.com", 20);

        // WHEN & THEN
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            userService.updateUser(999L, updateRequest);
        });

        assertEquals("Пользователь с id 999 не найден", exception.getMessage());
        verify(userRepository, never()).update(any(User.class));
    }

    @Test
    @DisplayName("Обновление пользователя - email уже занят другим пользователем - исключение")
    void updateUser_EmailAlreadyUsedByOtherUser_ShouldThrowException() {
        // GIVEN: существует другой пользователь с новым email
        User otherUser = new User("Other", "taken@example.com", 40);
        otherUser.setId(2L);

        when(userRepository.findById(1L)).thenReturn(testUser);
        when(userRepository.findByEmail("taken@example.com")).thenReturn(otherUser);

        UserRequest updateRequest = new UserRequest("Test", "taken@example.com", 25);

        // WHEN & THEN
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            userService.updateUser(1L, updateRequest);
        });

        assertEquals("Email taken@example.com уже используется другим пользователем",
                exception.getMessage());
    }

    // ТЕСТЫ ДЛЯ deleteUser()

    @Test
    @DisplayName("Удаление пользователя - успешный сценарий")
    void deleteUser_Success_ShouldDeleteUser() {
        // GIVEN
        when(userRepository.findById(1L)).thenReturn(testUser);
        doNothing().when(userRepository).delete(any(User.class));

        // WHEN (не выбрасывает исключений)
        assertDoesNotThrow(() -> userService.deleteUser(1L));

        // THEN: проверяем, что delete был вызван
        verify(userRepository, times(1)).delete(testUser);
    }

    @Test
    @DisplayName("Удаление пользователя - пользователь не найден - исключение")
    void deleteUser_UserNotFound_ShouldThrowException() {
        // GIVEN
        when(userRepository.findById(999L)).thenReturn(null);

        // WHEN & THEN
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            userService.deleteUser(999L);
        });

        assertEquals("Пользователь с id 999 не найден", exception.getMessage());
        verify(userRepository, never()).delete(any(User.class));
    }
}