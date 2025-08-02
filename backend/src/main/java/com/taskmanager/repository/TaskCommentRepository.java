package com.taskmanager.repository;

import com.taskmanager.entity.TaskComment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskCommentRepository extends JpaRepository<TaskComment, Long> {

    /**
     * 根据任务ID查找评论
     */
    Page<TaskComment> findByTaskIdOrderByCreatedAtDesc(Long taskId, Pageable pageable);

    /**
     * 根据任务ID查找所有评论
     */
    List<TaskComment> findByTaskIdOrderByCreatedAtDesc(Long taskId);

    /**
     * 根据用户ID查找评论
     */
    Page<TaskComment> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    /**
     * 统计任务的评论数量
     */
    @Query("SELECT COUNT(c) FROM TaskComment c WHERE c.task.id = :taskId")
    Long countByTaskId(@Param("taskId") Long taskId);

    /**
     * 删除任务的所有评论
     */
    void deleteByTaskId(Long taskId);
}
