package org.example;

import org.example.model.User;
import org.example.service.UserService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.junit4.SpringRunner;

import static org.junit.Assert.*;

@RunWith(SpringRunner.class)
@SpringBootTest
public class AppTest {

    @Autowired
    private UserService userService;

    @Test
    public void testCompleteUserOperations() {
        StringBuilder resultCode = new StringBuilder();

        try {
            // 1. Инициализация сессии и получение всех пользователей
            System.out.println("=== Шаг 1: Получение всех пользователей и session ID ===");
            ResponseEntity<String> usersResponse = userService.getAllUsers();
            assertNotNull("Response should not be null", usersResponse);
            assertNotNull("Session ID should be set", userService.getSessionId());

            System.out.println("Session ID: " + userService.getSessionId());
            System.out.println("Users response: " + usersResponse.getBody());

            // 2. Сохранение пользователя
            System.out.println("\n=== Шаг 2: Сохранение пользователя ===");
            User newUser = new User(3L, "James", "Brown", (byte)30);
            String firstPart = userService.saveUser(newUser);

            assertNotNull("First part of code should not be null", firstPart);
            resultCode.append(firstPart);
            System.out.println("Пользователь сохранен: " + newUser);
            System.out.println("Первая часть кода: " + firstPart);

            // 3. Изменение пользователя
            System.out.println("\n=== Шаг 3: Изменение пользователя ===");
            User updatedUser = new User(3L, "Thomas", "Shelby", (byte)35);
            String secondPart = userService.updateUser(updatedUser);

            assertNotNull("Second part of code should not be null", secondPart);
            resultCode.append(secondPart);
            System.out.println("Пользователь изменен: " + updatedUser);
            System.out.println("Вторая часть кода: " + secondPart);

            // 4. Удаление пользователя
            System.out.println("\n=== Шаг 4: Удаление пользователя ===");
            String thirdPart = userService.deleteUser(3L);

            assertNotNull("Third part of code should not be null", thirdPart);
            resultCode.append(thirdPart);
            System.out.println("Пользователь с ID=3 удален");
            System.out.println("Третья часть кода: " + thirdPart);

            // Проверка результата
            System.out.println("\n=== ИТОГОВЫЙ РЕЗУЛЬТАТ ===");
            System.out.println("Полученный код: " + resultCode.toString());
            System.out.println("Длина кода: " + resultCode.length());

            // Проверяем что код состоит из 18 символов
            assertEquals("Code should be 18 characters long", 18, resultCode.length());

        } catch (Exception e) {
            e.printStackTrace();
            fail("Test failed with exception: " + e.getMessage());
        }
    }
}