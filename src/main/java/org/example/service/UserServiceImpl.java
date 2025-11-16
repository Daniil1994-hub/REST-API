package org.example.service;

import org.example.model.User;
import org.example.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    private static final String BASE_URL = "http://94.198.50.185:7081/api/users";
    private final RestTemplate restTemplate;
    private final UserRepository userRepository;
    private String sessionId;

    @Autowired
    public UserServiceImpl(RestTemplate restTemplate, UserRepository userRepository) {
        this.restTemplate = restTemplate;
        this.userRepository = userRepository;
    }

    public String getSessionId() {
        return sessionId;
    }

    // 1. Получение всех пользователей и сохранение session id
    public ResponseEntity<String> getAllUsers() {
        ResponseEntity<String> response = restTemplate.getForEntity(BASE_URL, String.class);

        // Извлекаем session id из cookies
        List<String> cookies = response.getHeaders().get("Set-Cookie");
        if (cookies != null && !cookies.isEmpty()) {
            for (String cookie : cookies) {
                if (cookie.contains("JSESSIONID")) {
                    sessionId = cookie.split(";")[0];
                    System.out.println("Session ID получен: " + sessionId);

                    // Логируем в БД
                    User logUser = new User();
                    logUser.setName("SESSION_INIT");
                    logUser.setLastName("Session initialized: " + sessionId.substring(0, Math.min(sessionId.length(), 50)));
                    userRepository.save(logUser);
                    break;
                }
            }
        }

        return response;
    }

    // 2. Сохранение пользователя
    public String saveUser(User user) {
        if (sessionId == null) {
            throw new IllegalStateException("Session ID не установлен! Сначала выполните getAllUsers()");
        }

        // Сохраняем пользователя в нашу БД перед отправкой на внешний API
        User savedUser = userRepository.save(user);
        System.out.println("Пользователь сохранен в локальную БД с ID: " + savedUser.getId());

        HttpHeaders headers = createHeadersWithSession();
        HttpEntity<User> request = new HttpEntity<>(user, headers);

        ResponseEntity<String> response = restTemplate.postForEntity(BASE_URL, request, String.class);

        return response.getBody();
    }

    // 3. Изменение пользователя
    public String updateUser(User user) {
        if (sessionId == null) {
            throw new IllegalStateException("Session ID не установлен! Сначала выполните getAllUsers()");
        }

        // Обновляем пользователя в нашей БД
        if (userRepository.existsById(user.getId())) {
            userRepository.save(user);
            System.out.println("Пользователь обновлен в локальной БД: " + user.getId());
        }

        HttpHeaders headers = createHeadersWithSession();
        HttpEntity<User> request = new HttpEntity<>(user, headers);

        ResponseEntity<String> response = restTemplate.exchange(
                BASE_URL,
                HttpMethod.PUT,
                request,
                String.class
        );

        return response.getBody();
    }

    // 4. Удаление пользователя
    public String deleteUser(Long userId) {
        if (sessionId == null) {
            throw new IllegalStateException("Session ID не установлен! Сначала выполните getAllUsers()");
        }

        HttpHeaders headers = createHeadersWithSession();
        HttpEntity<String> request = new HttpEntity<>(headers);

        ResponseEntity<String> response = restTemplate.exchange(
                BASE_URL + "/" + userId,
                HttpMethod.DELETE,
                request,
                String.class
        );

        if (userRepository.existsById(userId)) {
            userRepository.deleteById(userId);
            System.out.println("Пользователь удален из локальной БД: " + userId);
        }

        return response.getBody();
    }

    private HttpHeaders createHeadersWithSession() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Cookie", sessionId);
        return headers;
    }
}