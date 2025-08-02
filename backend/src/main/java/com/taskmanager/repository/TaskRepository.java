package com.taskmanager.repository;

import com.taskmanager.entity.Task;
import com.taskmanager.enums.TaskPriority;
import com.taskmanager.enums.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    /**
     * 根据创建者查找任务
     */
    Page<Task> findByCreatorId(Long creatorId, Pageable pageable);

    /**
     * 根据分配者查找任务
     */
    Page<Task> findByAssigneeId(Long assigneeId, Pageable pageable);

    /**
     * 根据状态查找任务
     */
    Page<Task> findByStatus(TaskStatus status, Pageable pageable);

    /**
     * 根据优先级查找任务
     */
    Page<Task> findByPriority(TaskPriority priority, Pageable pageable);

    /**
     * 根据分类查找任务
     */
    Page<Task> findByCategoryId(Long categoryId, Pageable pageable);

    /**
     * 根据标题模糊查询
     */
    @Query("SELECT t FROM Task t WHERE t.title LIKE %:keyword% OR t.description LIKE %:keyword%")
    Page<Task> findByTitleOrDescriptionContaining(@Param("keyword") String keyword, Pageable pageable);

    /**
     * 查找即将到期的任务
     */
    @Query("SELECT t FROM Task t WHERE t.dueDate BETWEEN :startDate AND :endDate AND t.status != 'COMPLETED'")
    List<Task> findTasksDueSoon(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    /**
     * 查找已过期的任务
     */
    @Query("SELECT t FROM Task t WHERE t.dueDate < :currentDate AND t.status != 'COMPLETED'")
    List<Task> findOverdueTasks(@Param("currentDate") LocalDateTime currentDate);

    /**
     * 根据用户和状态查找任务
     */
    @Query("SELECT t FROM Task t WHERE (t.creator.id = :userId OR t.assignee.id = :userId) AND t.status = :status")
    Page<Task> findByUserAndStatus(@Param("userId") Long userId, @Param("status") TaskStatus status, Pageable pageable);

    /**
     * 统计用户的任务数量
     */
    @Query("SELECT COUNT(t) FROM Task t WHERE t.assignee.id = :userId AND t.status = :status")
    Long countByAssigneeIdAndStatus(@Param("userId") Long userId, @Param("status") TaskStatus status);

    /**
     * 复合查询
     */
    @Query("SELECT t FROM Task t WHERE " +
           "(:status IS NULL OR t.status = :status) AND " +
           "(:priority IS NULL OR t.priority = :priority) AND " +
           "(:categoryId IS NULL OR t.category.id = :categoryId) AND " +
           "(:assigneeId IS NULL OR t.assignee.id = :assigneeId)")
    Page<Task> findTasksWithFilters(@Param("status") TaskStatus status,
                                   @Param("priority") TaskPriority priority,
                                   @Param("categoryId") Long categoryId,
                                   @Param("assigneeId") Long assigneeId,
                                   Pageable pageable);
}
