package com.taskmanager.repository;

import com.taskmanager.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    /**
     * 根据名称查找分类
     */
    Optional<Category> findByName(String name);

    /**
     * 检查分类名称是否存在
     */
    boolean existsByName(String name);

    /**
     * 查找活跃的分类
     */
    List<Category> findByIsActiveTrueOrderByName();

    /**
     * 根据名称模糊查询
     */
    @Query("SELECT c FROM Category c WHERE c.name LIKE %:keyword% OR c.description LIKE %:keyword%")
    List<Category> findByNameOrDescriptionContaining(@Param("keyword") String keyword);

    /**
     * 统计分类下的任务数量
     */
    @Query("SELECT COUNT(t) FROM Task t WHERE t.category.id = :categoryId")
    Long countTasksByCategoryId(@Param("categoryId") Long categoryId);
}
