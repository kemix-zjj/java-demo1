package com.example.demo.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户实体，和数据库表 user 一一对应。
 *
 * 数据流中的位置：只在 Mapper ↔ Service 之间流转，绝对不会直接返回给前端。
 *
 * MyBatis-Plus 相关注解：
 * 1. @TableName("`user`")：告诉 MP 查哪张表。user 是 MySQL 关键字，所以用反引号包起来；
 * 2. @TableId(type = IdType.AUTO)：主键使用数据库自增，insert 后 MP 会自动回填 id；
 * 3. @TableField(fill = ...)：createdAt / updatedAt 交给 MyMetaObjectHandler 自动填充，
 *    Service 里不再手写 setCreatedAt(now)。
 *
 * 列名仍按下划线 → 驼峰自动映射（application.yml 里 map-underscore-to-camel-case）。
 */
@Data
@TableName("`user`")
public class User {

    /** 主键，数据库自增；insert 后 MP 回填到该属性 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户名，数据库唯一索引 uk_username */
    private String username;

    /** 邮箱 */
    private String email;

    /** 年龄 */
    private Integer age;

    /** 创建时间，插入时自动填充，对应列 created_at */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /** 更新时间，插入和更新时都自动填充，对应列 updated_at */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
