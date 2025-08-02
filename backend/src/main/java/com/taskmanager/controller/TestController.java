package com.taskmanager.controller;

import com.taskmanager.entity.User;
import com.taskmanager.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/test")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class TestController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @GetMapping("/password-check")
    public ResponseEntity<Map<String, Object>> checkPassword(
            @RequestParam String username,
            @RequestParam String password) {
        
        Map<String, Object> result = new HashMap<>();
        
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isEmpty()) {
            result.put("error", "用户不存在");
            return ResponseEntity.badRequest().body(result);
        }
        
        User user = userOpt.get();
        boolean matches = passwordEncoder.matches(password, user.getPassword());
        
        result.put("username", username);
        result.put("passwordMatches", matches);
        result.put("storedPasswordHash", user.getPassword());
        result.put("inputPassword", password);
        result.put("userActive", user.getIsActive());
        result.put("userRole", user.getRole());
        
        return ResponseEntity.ok(result);
    }

    @GetMapping("/users")
    public ResponseEntity<Map<String, Object>> getAllUsers() {
        Map<String, Object> result = new HashMap<>();
        result.put("users", userRepository.findAll());
        result.put("count", userRepository.count());
        return ResponseEntity.ok(result);
    }
}
