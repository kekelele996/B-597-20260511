-- 设置字符集
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS memo_db
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE memo_db;

-- 创建备忘录表
DROP TABLE IF EXISTS memo;
CREATE TABLE memo (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL COMMENT '标题',
    content TEXT COMMENT '内容',
    color VARCHAR(20) DEFAULT '#ffffff' COMMENT '标签颜色',
    completed BOOLEAN DEFAULT FALSE COMMENT '是否完成',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_completed (completed),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='备忘录表';

-- 插入示例数据
INSERT INTO memo (title, content, color, completed) VALUES
('欢迎使用备忘录', '这是一个简洁优雅的备忘录应用，支持创建、编辑、删除和标记完成备忘录。', '#667eea', FALSE),
('待办事项', '1. 完成项目报告\n2. 准备会议材料\n3. 回复邮件', '#fb7185', FALSE),
('学习计划', 'Vue3 组合式 API\nTypeScript 进阶\nDocker 容器化部署', '#4ade80', FALSE),
('购物清单', '牛奶、面包、水果、蔬菜、鸡蛋', '#fbbf24', TRUE),
('读书笔记', '代码整洁之道\n\n好代码的特点：\n可读性强\n函数简短\n命名有意义', '#38bdf8', FALSE);

-- 显示插入的数据
SELECT * FROM memo ORDER BY created_at DESC;
