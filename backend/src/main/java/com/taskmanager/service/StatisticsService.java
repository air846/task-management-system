package com.taskmanager.service;

import com.taskmanager.enums.TaskStatus;
import com.taskmanager.repository.TaskRepository;
import com.taskmanager.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StatisticsService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    @Cacheable(value = "statistics", key = "'dashboard'")
    public Map<String, Object> getDashboardStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        // 总任务数
        long totalTasks = taskRepository.count();
        stats.put("totalTasks", totalTasks);
        
        // 各状态任务数量
        stats.put("todoTasks", taskRepository.countByAssigneeIdAndStatus(null, TaskStatus.TODO));
        stats.put("inProgressTasks", taskRepository.countByAssigneeIdAndStatus(null, TaskStatus.IN_PROGRESS));
        stats.put("completedTasks", taskRepository.countByAssigneeIdAndStatus(null, TaskStatus.COMPLETED));
        
        // 总用户数
        long totalUsers = userRepository.count();
        stats.put("totalUsers", totalUsers);
        
        // 活跃用户数
        long activeUsers = userRepository.findByIsActiveTrue().size();
        stats.put("activeUsers", activeUsers);
        
        return stats;
    }

    @Cacheable(value = "statistics", key = "'user:' + #userId")
    public Map<String, Object> getUserStatistics(Long userId) {
        Map<String, Object> stats = new HashMap<>();
        
        // 用户创建的任务数
        stats.put("createdTasks", taskRepository.findByCreatorId(userId, null).getTotalElements());
        
        // 用户分配的任务数
        stats.put("assignedTasks", taskRepository.findByAssigneeId(userId, null).getTotalElements());
        
        // 各状态任务数量
        stats.put("todoTasks", taskRepository.countByAssigneeIdAndStatus(userId, TaskStatus.TODO));
        stats.put("inProgressTasks", taskRepository.countByAssigneeIdAndStatus(userId, TaskStatus.IN_PROGRESS));
        stats.put("completedTasks", taskRepository.countByAssigneeIdAndStatus(userId, TaskStatus.COMPLETED));
        
        return stats;
    }
}
