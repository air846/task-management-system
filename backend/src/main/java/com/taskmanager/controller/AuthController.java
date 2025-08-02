package com.taskmanager.controller;

import com.taskmanager.dto.JwtResponse;
import com.taskmanager.dto.LoginRequest;
import com.taskmanager.dto.RegisterRequest;
import com.taskmanager.dto.UserResponse;
import com.taskmanager.entity.User;
import com.taskmanager.repository.UserRepository;
import com.taskmanager.service.AuthService;
import com.taskmanager.utils.JwtUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class AuthController {

    private final AuthService authService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    @GetMapping("/test")
    public ResponseEntity<Map<String, String>> test() {
        Map<String, String> response = new HashMap<>();
        response.put("message", "Auth controller is working");
        response.put("timestamp", LocalDateTime.now().toString());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/test-login")
    public ResponseEntity<Map<String, Object>> testLogin(@RequestBody LoginRequest loginRequest) {
        Map<String, Object> response = new HashMap<>();

        try {
            // 直接查询用户，不通过Spring Security
            Optional<User> userOpt = userRepository.findByUsername(loginRequest.getUsername());

            if (userOpt.isEmpty()) {
                response.put("success", false);
                response.put("message", "用户不存在");
                return ResponseEntity.ok(response);
            }

            User user = userOpt.get();
            boolean passwordMatches = passwordEncoder.matches(loginRequest.getPassword(), user.getPassword());

            response.put("success", passwordMatches);
            response.put("username", user.getUsername());
            response.put("email", user.getEmail());
            response.put("role", user.getRole());
            response.put("passwordMatches", passwordMatches);
            response.put("isActive", user.getIsActive());

            if (passwordMatches) {
                response.put("message", "密码验证成功");
            } else {
                response.put("message", "密码不匹配");
            }

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "测试登录失败: " + e.getMessage());
            response.put("error", e.getClass().getSimpleName());
            return ResponseEntity.ok(response);
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            // 添加详细的调试信息
            System.out.println("登录请求 - 用户名: " + loginRequest.getUsername());
            System.out.println("登录请求 - 密码: " + loginRequest.getPassword());

            // 临时解决方案：直接验证用户而不使用Spring Security
            Optional<User> userOpt = userRepository.findByUsername(loginRequest.getUsername());
            if (userOpt.isEmpty()) {
                throw new RuntimeException("用户不存在");
            }

            User user = userOpt.get();
            if (!user.getIsActive()) {
                throw new RuntimeException("用户已被禁用");
            }

            boolean passwordMatches = passwordEncoder.matches(loginRequest.getPassword(), user.getPassword());
            System.out.println("密码匹配结果: " + passwordMatches);
            System.out.println("存储的密码哈希: " + user.getPassword());

            if (!passwordMatches) {
                throw new RuntimeException("密码错误");
            }

            // 生成真正的JWT token
            String token = jwtUtils.generateTokenFromUsername(user.getUsername());

            UserResponse userResponse = new UserResponse();
            userResponse.setId(user.getId());
            userResponse.setUsername(user.getUsername());
            userResponse.setEmail(user.getEmail());
            userResponse.setRole(user.getRole());
            userResponse.setIsActive(user.getIsActive());

            JwtResponse jwtResponse = new JwtResponse(token, userResponse);
            return ResponseEntity.ok(jwtResponse);

        } catch (Exception e) {
            // 打印详细的错误信息
            System.out.println("登录失败 - 错误类型: " + e.getClass().getSimpleName());
            System.out.println("登录失败 - 错误消息: " + e.getMessage());
            e.printStackTrace();

            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            error.put("type", e.getClass().getSimpleName());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest registerRequest) {
        try {
            UserResponse userResponse = authService.register(registerRequest);
            return ResponseEntity.ok(userResponse);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
