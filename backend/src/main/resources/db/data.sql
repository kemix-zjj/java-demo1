-- ============================================================
-- 初始化测试数据（16 条，方便观察每页 10 条时的分页效果）
-- 执行前请先执行 schema.sql
-- 使用 INSERT IGNORE：重复执行时，用户名冲突的行会被跳过，不会报错
-- ============================================================

USE `demo_db`;

INSERT IGNORE INTO `user` (`username`, `email`, `age`, `created_at`, `updated_at`)
VALUES ('zhangsan', 'zhangsan@example.com', 28, NOW(), NOW()),
       ('lisi', 'lisi@example.com', 32, NOW(), NOW()),
       ('wangwu', 'wangwu@example.com', 25, NOW(), NOW()),
       ('zhaoliu', 'zhaoliu@example.com', 41, NOW(), NOW()),
       ('sunqi', 'sunqi@example.com', 30, NOW(), NOW()),
       ('zhouba', 'zhouba@example.com', 22, NOW(), NOW()),
       ('wujiu', 'wujiu@example.com', 35, NOW(), NOW()),
       ('zhengshi', 'zhengshi@example.com', 27, NOW(), NOW()),
       ('chenyi', 'chenyi@example.com', 24, NOW(), NOW()),
       ('linger', 'linger@example.com', 39, NOW(), NOW()),
       ('hansan', 'hansan@example.com', 31, NOW(), NOW()),
       ('xusi', 'xusi@example.com', 26, NOW(), NOW()),
       ('qianwu', 'qianwu@example.com', 45, NOW(), NOW()),
       ('yuliu', 'yuliu@example.com', 29, NOW(), NOW()),
       ('fengqi', 'fengqi@example.com', 33, NOW(), NOW()),
       ('chuba', 'chuba@example.com', 38, NOW(), NOW());
