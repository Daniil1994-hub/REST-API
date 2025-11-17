package org.example.service;

import org.example.model.User;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface UserService {
    String test();
    ResponseEntity<String> init();
    String saveUser(User user);
    String updateUser(User user);
    String deleteUser(Long userId);
    String getSessionId();
}