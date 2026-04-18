CREATE DATABASE IF NOT EXISTS `daily_tracker` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE `daily_tracker`;

-- 1. 每日计划 (Daily Plan)
CREATE TABLE IF NOT EXISTS `daily_plan` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `title` VARCHAR(255) NOT NULL COMMENT '计划标题',
    `content` TEXT COMMENT '计划详情',
    `priority` TINYINT DEFAULT 1 COMMENT '优先级: 1-低, 2-中, 3-高',
    `category` VARCHAR(50) DEFAULT '其他' COMMENT '分类标签',
    `start_time` TIME DEFAULT NULL COMMENT '开始时间',
    `end_time` TIME DEFAULT NULL COMMENT '结束时间',
    `sub_tasks` TEXT DEFAULT NULL COMMENT '子任务清单 (JSON)',
    `is_recurring` TINYINT DEFAULT 0 COMMENT '是否重复任务: 0-否, 1-是',
    `frequency` VARCHAR(20) DEFAULT NULL COMMENT '重复频率: daily, weekly, monthly',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态: 0-未完成, 1-已完成',
    `plan_date` DATE NOT NULL COMMENT '计划所属日期',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_plan_date` (`plan_date`),
    INDEX `idx_recurring` (`is_recurring`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='每日计划表';

-- 2. 每日摘录 (Daily Excerpt)
CREATE TABLE IF NOT EXISTS `daily_excerpt` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `content` TEXT NOT NULL COMMENT '摘录内容',
    `source` VARCHAR(255) COMMENT '来源，如书名、文章链接',
    `author` VARCHAR(100) COMMENT '原作者',
    `excerpt_date` DATE NOT NULL COMMENT '摘录日期',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_excerpt_date` (`excerpt_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='每日摘录表';

-- 3. 每日记账 (Daily Accounting)
CREATE TABLE IF NOT EXISTS `daily_accounting` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `type` TINYINT NOT NULL COMMENT '类型: 1-收入, 2-支出',
    `category` VARCHAR(100) NOT NULL COMMENT '分类，如：餐饮、交通、工资等',
    `amount` DECIMAL(10,2) NOT NULL COMMENT '金额',
    `remark` VARCHAR(255) COMMENT '备注',
    `record_date` DATE NOT NULL COMMENT '记账日期',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_record_date` (`record_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='每日记账表';

-- 4. 每日总结 (Daily Summary)
CREATE TABLE IF NOT EXISTS `daily_summary` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `content` TEXT NOT NULL COMMENT '总结内容',
    `mood` VARCHAR(50) COMMENT '今日心情',
    `summary_date` DATE NOT NULL COMMENT '总结日期',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_summary_date` (`summary_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='每日总结表';
