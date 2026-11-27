-- ============================================================
-- 建库建表脚本
-- 执行方式（二选一）：
--   1) 命令行：mysql -uroot -p < schema.sql
--   2) Navicat / DataGrip / MySQL Workbench 中直接运行
-- 说明：脚本可重复执行（IF NOT EXISTS），不会删除已有数据。
-- ============================================================

-- 1. 建库（本项目固定使用 demo_db）
CREATE DATABASE IF NOT EXISTS `demo_db`
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_general_ci;

USE `demo_db`;

-- 2. 建表
--    user 是 MySQL 关键字，所以表名统一加反引号
CREATE TABLE IF NOT EXISTS `user`
(
    `id`         BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键，自增',
    `username`   VARCHAR(50)  NOT NULL COMMENT '用户名，全局唯一',
    `email`      VARCHAR(100) NOT NULL COMMENT '邮箱',
    `age`        INT          NULL COMMENT '年龄',
    `created_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    -- 用户名唯一索引：Service 会先查一次，这里再兜底防止并发重复
    UNIQUE KEY `uk_username` (`username`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT ='用户表';
