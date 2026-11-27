package com.example.demo.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户实体，和数据库表 user 一一对应。
 *
 * 数据流中的位置：只在 Mapper ↔ Service 之间流转，绝对不会直接返回给前端。
 * UserMapper.xml 通过 resultMap 把下划线列名（created_at）映射到驼峰属性（createdAt）。
 */
@Data
public class User {

    /** 主键，自增；insert 时由 MyBatis 回填到该属性 */
    private Long id;

    /** 用户名，数据库唯一索引 uk_username */
    private String username;

    /** 邮箱 */
    private String email;

    /** 年龄 */
    private Integer age;

    /** 创建时间，对应列 created_at */
    private LocalDateTime createdAt;

    /** 更新时间，对应列 updated_at */
    private LocalDateTime updatedAt;
}
