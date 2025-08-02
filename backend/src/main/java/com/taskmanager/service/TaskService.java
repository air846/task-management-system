package com.taskmanager.service;

import com.taskmanager.dto.TaskRequest;
import com.taskmanager.dto.TaskResponse;
import com.taskmanager.entity.Category;
import com.taskmanager.entity.Task;
import com.taskmanager.entity.User;
import com.taskmanager.enums.TaskPriority;
import com.taskmanager.enums.TaskStatus;
import com.taskmanager.repository.CategoryRepository;
import com.taskmanager.repository.TaskCommentRepository;
import com.taskmanager.repository.TaskRepository;
import com.taskmanager.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final TaskCommentRepository taskCommentRepository;

    public TaskResponse createTask(TaskRequest taskRequest, Long creatorId) {
        User creator = userRepository.findById(creatorId)
                .orElseThrow(() -> new RuntimeException("创建者不存在"));

        Task task = new Task();
        task.setTitle(taskRequest.getTitle());
        task.setDescription(taskRequest.getDescription());
        task.setStatus(taskRequest.getStatus());
        task.setPriority(taskRequest.getPriority());
        task.setDueDate(taskRequest.getDueDate());
        task.setProgress(taskRequest.getProgress());
        task.setCreator(creator);

        // 设置分类
        if (taskRequest.getCategoryId() != null) {
            Category category = categoryRepository.findById(taskRequest.getCategoryId())
                    .orElseThrow(() -> new RuntimeException("分类不存在"));
            task.setCategory(category);
        }

        // 设置分配者
        if (taskRequest.getAssigneeId() != null) {
            User assignee = userRepository.findById(taskRequest.getAssigneeId())
                    .orElseThrow(() -> new RuntimeException("分配者不存在"));
            task.setAssignee(assignee);
        }

        Task savedTask = taskRepository.save(task);
        return convertToTaskResponse(savedTask);
    }

    @Cacheable(value = "tasks", key = "#id")
    public TaskResponse getTaskById(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("任务不存在"));
        return convertToTaskResponse(task);
    }

    public Page<TaskResponse> getAllTasks(Pageable pageable) {
        return taskRepository.findAll(pageable)
                .map(this::convertToTaskResponse);
    }

    public Page<TaskResponse> getTasksByCreator(Long creatorId, Pageable pageable) {
        return taskRepository.findByCreatorId(creatorId, pageable)
                .map(this::convertToTaskResponse);
    }

    public Page<TaskResponse> getTasksByAssignee(Long assigneeId, Pageable pageable) {
        return taskRepository.findByAssigneeId(assigneeId, pageable)
                .map(this::convertToTaskResponse);
    }

    public Page<TaskResponse> getTasksByStatus(TaskStatus status, Pageable pageable) {
        return taskRepository.findByStatus(status, pageable)
                .map(this::convertToTaskResponse);
    }

    public Page<TaskResponse> searchTasks(String keyword, Pageable pageable) {
        return taskRepository.findByTitleOrDescriptionContaining(keyword, pageable)
                .map(this::convertToTaskResponse);
    }

    @CacheEvict(value = "tasks", key = "#id")
    public TaskResponse updateTask(Long id, TaskRequest taskRequest) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("任务不存在"));

        task.setTitle(taskRequest.getTitle());
        task.setDescription(taskRequest.getDescription());
        task.setStatus(taskRequest.getStatus());
        task.setPriority(taskRequest.getPriority());
        task.setDueDate(taskRequest.getDueDate());
        task.setProgress(taskRequest.getProgress());

        // 更新完成时间
        if (taskRequest.getStatus() == TaskStatus.COMPLETED && task.getCompletedAt() == null) {
            task.setCompletedAt(LocalDateTime.now());
        } else if (taskRequest.getStatus() != TaskStatus.COMPLETED) {
            task.setCompletedAt(null);
        }

        // 更新分类
        if (taskRequest.getCategoryId() != null) {
            Category category = categoryRepository.findById(taskRequest.getCategoryId())
                    .orElseThrow(() -> new RuntimeException("分类不存在"));
            task.setCategory(category);
        } else {
            task.setCategory(null);
        }

        // 更新分配者
        if (taskRequest.getAssigneeId() != null) {
            User assignee = userRepository.findById(taskRequest.getAssigneeId())
                    .orElseThrow(() -> new RuntimeException("分配者不存在"));
            task.setAssignee(assignee);
        } else {
            task.setAssignee(null);
        }

        Task updatedTask = taskRepository.save(task);
        return convertToTaskResponse(updatedTask);
    }

    @CacheEvict(value = "tasks", key = "#id")
    public void deleteTask(Long id) {
        if (!taskRepository.existsById(id)) {
            throw new RuntimeException("任务不存在");
        }
        taskRepository.deleteById(id);
    }

    public List<TaskResponse> getTasksDueSoon() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime threeDaysLater = now.plusDays(3);
        
        return taskRepository.findTasksDueSoon(now, threeDaysLater)
                .stream()
                .map(this::convertToTaskResponse)
                .collect(Collectors.toList());
    }

    public List<TaskResponse> getOverdueTasks() {
        LocalDateTime now = LocalDateTime.now();
        
        return taskRepository.findOverdueTasks(now)
                .stream()
                .map(this::convertToTaskResponse)
                .collect(Collectors.toList());
    }

    public Page<TaskResponse> getTasksWithFilters(TaskStatus status, TaskPriority priority, 
                                                 Long categoryId, Long assigneeId, Pageable pageable) {
        return taskRepository.findTasksWithFilters(status, priority, categoryId, assigneeId, pageable)
                .map(this::convertToTaskResponse);
    }

    private TaskResponse convertToTaskResponse(Task task) {
        TaskResponse response = new TaskResponse();
        response.setId(task.getId());
        response.setTitle(task.getTitle());
        response.setDescription(task.getDescription());
        response.setStatus(task.getStatus());
        response.setPriority(task.getPriority());
        response.setDueDate(task.getDueDate());
        response.setCompletedAt(task.getCompletedAt());
        response.setProgress(task.getProgress());
        response.setCreatedAt(task.getCreatedAt());
        response.setUpdatedAt(task.getUpdatedAt());

        // 设置分类信息
        if (task.getCategory() != null) {
            response.setCategory(convertToCategoryResponse(task.getCategory()));
        }

        // 设置创建者信息
        if (task.getCreator() != null) {
            response.setCreator(convertToUserResponse(task.getCreator()));
        }

        // 设置分配者信息
        if (task.getAssignee() != null) {
            response.setAssignee(convertToUserResponse(task.getAssignee()));
        }

        // 设置评论数量
        response.setCommentCount(taskCommentRepository.countByTaskId(task.getId()));

        return response;
    }

    // 这里需要引用其他服务的转换方法，为了简化，直接在这里实现
    private com.taskmanager.dto.CategoryResponse convertToCategoryResponse(Category category) {
        com.taskmanager.dto.CategoryResponse response = new com.taskmanager.dto.CategoryResponse();
        response.setId(category.getId());
        response.setName(category.getName());
        response.setDescription(category.getDescription());
        response.setColor(category.getColor());
        response.setIsActive(category.getIsActive());
        response.setCreatedAt(category.getCreatedAt());
        response.setUpdatedAt(category.getUpdatedAt());
        return response;
    }

    private com.taskmanager.dto.UserResponse convertToUserResponse(User user) {
        com.taskmanager.dto.UserResponse response = new com.taskmanager.dto.UserResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setRole(user.getRole());
        response.setAvatarUrl(user.getAvatarUrl());
        response.setIsActive(user.getIsActive());
        response.setCreatedAt(user.getCreatedAt());
        response.setUpdatedAt(user.getUpdatedAt());
        return response;
    }
}
