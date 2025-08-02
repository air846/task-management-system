package com.taskmanager.config;

import com.taskmanager.entity.Category;
import com.taskmanager.entity.User;
import com.taskmanager.enums.UserRole;
import com.taskmanager.repository.CategoryRepository;
import com.taskmanager.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DatabaseInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        log.info("开始初始化数据库数据...");
        
        try {
            initializeUsers();
            initializeCategories();
            log.info("数据库初始化完成！");
        } catch (Exception e) {
            log.error("数据库初始化失败: {}", e.getMessage(), e);
        }
    }

    private void initializeUsers() {
        // 检查是否已有管理员用户
        if (!userRepository.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setEmail("admin@taskmanager.com");
            admin.setRole(UserRole.ADMIN);
            admin.setIsActive(true);
            userRepository.save(admin);
            log.info("创建默认管理员用户: admin");
        }

        // 检查是否已有项目经理用户
        if (!userRepository.existsByUsername("manager1")) {
            User manager = new User();
            manager.setUsername("manager1");
            manager.setPassword(passwordEncoder.encode("user123"));
            manager.setEmail("manager1@taskmanager.com");
            manager.setRole(UserRole.MANAGER);
            manager.setIsActive(true);
            userRepository.save(manager);
            log.info("创建默认项目经理用户: manager1");
        }

        // 检查是否已有普通用户
        if (!userRepository.existsByUsername("user1")) {
            User user = new User();
            user.setUsername("user1");
            user.setPassword(passwordEncoder.encode("user123"));
            user.setEmail("user1@taskmanager.com");
            user.setRole(UserRole.USER);
            user.setIsActive(true);
            userRepository.save(user);
            log.info("创建默认普通用户: user1");
        }
    }

    private void initializeCategories() {
        // 检查是否已有分类数据
        if (categoryRepository.count() == 0) {
            String[][] categories = {
                {"工作", "工作相关任务", "#007bff"},
                {"个人", "个人事务", "#28a745"},
                {"学习", "学习计划", "#ffc107"},
                {"项目", "项目管理", "#dc3545"},
                {"其他", "其他类型任务", "#6c757d"}
            };

            for (String[] categoryData : categories) {
                Category category = new Category();
                category.setName(categoryData[0]);
                category.setDescription(categoryData[1]);
                category.setColor(categoryData[2]);
                category.setIsActive(true);
                categoryRepository.save(category);
                log.info("创建默认分类: {}", categoryData[0]);
            }
        }
    }
}
