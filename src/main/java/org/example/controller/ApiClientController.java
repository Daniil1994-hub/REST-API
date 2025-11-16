package org.example.controller;

import org.example.model.User;
import org.example.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

//Ответный код : 5ebfebe7cb97bbd25d

@RestController
@RequestMapping("/api/local")
public class ApiClientController {

    private final UserService userService;

    @Autowired
    public ApiClientController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/init")
    public ResponseEntity<String> initializeSession() {
        return userService.getAllUsers();
    }

    @PostMapping("/users")
    public String createUser(@RequestBody User user) {
        return userService.saveUser(user);
    }

    @PutMapping("/users")
    public String updateUser(@RequestBody User user) {
        return userService.updateUser(user);
    }

    @DeleteMapping("/users/{id}")
    public String deleteUser(@PathVariable Long id) {
        return userService.deleteUser(id);
    }
}