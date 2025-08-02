package com.taskmanager.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "categories")
public class Category extends BaseEntity {

    @NotBlank(message = "分类名称不能为空")
    @Size(max = 100, message = "分类名称长度不能超过100个字符")
    @Column(name = "name", nullable = false)
    private String name;

    @Size(max = 500, message = "分类描述长度不能超过500个字符")
    @Column(name = "description")
    private String description;

    @Column(name = "color")
    private String color = "#007bff"; // 默认蓝色

    @Column(name = "is_active")
    private Boolean isActive = true;

    // 该分类下的任务
    @OneToMany(mappedBy = "category", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Task> tasks;
}
