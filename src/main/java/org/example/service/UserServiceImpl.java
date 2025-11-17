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

    public String test() {
        RestTemplate restTemplate = new RestTemplate();

        // 1. Получение всех пользователей и сохранение session id
        ResponseEntity<String> response = restTemplate.exchange(
                BASE_URL, HttpMethod.GET, null, String.class);

        String sessionId = response.getHeaders().getFirst(HttpHeaders.SET_COOKIE);
        System.out.println("Session ID: " + sessionId);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Cookie", sessionId);

        // 2. Сохранение пользователя
        User newUser = new User(3L, "James", "Brown", (byte) 30);
        HttpEntity<User> createRequest = new HttpEntity<>(newUser, headers);
        String code1 = restTemplate.postForEntity(BASE_URL, createRequest, String.class).getBody();

        // 3. Изменение пользователя
        newUser.setName("Thomas");
        newUser.setLastName("Shelby");
        HttpEntity<User> updateRequest = new HttpEntity<>(newUser, headers);
        String code2 = restTemplate.exchange(BASE_URL, HttpMethod.PUT, updateRequest, String.class).getBody();

        // 4. Удаление пользователя
        HttpEntity<String> deleteRequest = new HttpEntity<>(headers);
        String code3 = restTemplate.exchange(BASE_URL + "/3", HttpMethod.DELETE, deleteRequest, String.class).getBody();

        String finalCode = code1 + code2 + code3;
        System.out.println("CODE: " + finalCode);
        return finalCode;
    }

    // 1. Получение всех пользователей и сохранение session id
    public ResponseEntity<String> init() {
        ResponseEntity<String> response = restTemplate.getForEntity(BASE_URL, String.class);

        // Извлекаем session id из cookies
        List<String> cookies = response.getHeaders().get("Set-Cookie");
        cookies.forEach(System.out::println);
        if (cookies != null && !cookies.isEmpty()) {
            for (String cookie : cookies) {
                if (cookie.contains("JSESSIONID")) {
                    sessionId = cookie;
                    System.out.println("Session ID получен: " + sessionId);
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
        System.out.println("saveUser: " + sessionId);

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
        System.out.println("updateUser: " + sessionId);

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

        return response.getBody();
    }

    private HttpHeaders createHeadersWithSession() {
        HttpHeaders headers = new HttpHeaders();
        //headers.setContentType(MediaType.APPLICATION_JSON);
        headers.add("Cookie", sessionId);
        return headers;
    }
}