# 每日追踪记录系统 (Daily Tracker) 项目设计与开发计划

本项目旨在开发一个集**每日计划**、**每日摘录**、**每日记账**和**每日总结**于一体的个人日常管理系统。

## 一、 技术栈选择

*   **前端**: Vue 3 (Composition API) + TypeScript + Vite + Vue Router + Pinia + Element Plus (UI框架) + Tailwind CSS (辅助样式)
*   **后端**: Java 17 + Spring Boot 3 + MyBatis-Plus
*   **数据库**: MySQL 8.0

## 二、 核心功能模块与数据库设计

为了简化初期开发，我们先假设为单用户系统（重点关注核心业务流）。

### 1. 每日计划 (Daily Plan)
用于记录当天的待办事项和计划安排。
*   **表名**: `daily_plan`
*   **字段**:
    *   `id` (BIGINT, 主键)
    *   `title` (VARCHAR, 计划标题)
    *   `content` (TEXT, 计划详情 - 可选)
    *   `status` (TINYINT, 状态: 0-未完成, 1-已完成)
    *   `plan_date` (DATE, 计划所属日期)
    *   `create_time` (DATETIME, 创建时间)
    *   `update_time` (DATETIME, 更新时间)

### 2. 每日摘录 (Daily Excerpt)
用于记录当天看到的金句、文章片段等。
*   **表名**: `daily_excerpt`
*   **字段**:
    *   `id` (BIGINT, 主键)
    *   `content` (TEXT, 摘录内容)
    *   `source` (VARCHAR, 来源，如书名、文章链接 - 可选)
    *   `author` (VARCHAR, 原作者 - 可选)
    *   `excerpt_date` (DATE, 摘录日期)
    *   `create_time` (DATETIME, 创建时间)
    *   `update_time` (DATETIME, 更新时间)

### 3. 每日记账 (Daily Accounting)
用于记录当天的收入和支出。
*   **表名**: `daily_accounting`
*   **字段**:
    *   `id` (BIGINT, 主键)
    *   `type` (TINYINT, 类型: 1-收入, 2-支出)
    *   `category` (VARCHAR, 分类，如：餐饮、交通、工资等)
    *   `amount` (DECIMAL(10,2), 金额)
    *   `remark` (VARCHAR, 备注 - 可选)
    *   `record_date` (DATE, 记账日期)
    *   `create_time` (DATETIME, 创建时间)
    *   `update_time` (DATETIME, 更新时间)

### 4. 每日总结 (Daily Summary)
用于记录当天的复盘、心情和整体总结。
*   **表名**: `daily_summary`
*   **字段**:
    *   `id` (BIGINT, 主键)
    *   `content` (TEXT, 总结内容)
    *   `mood` (VARCHAR, 今日心情，如：开心、平淡、沮丧)
    *   `summary_date` (DATE, 总结日期，唯一键约束)
    *   `create_time` (DATETIME, 创建时间)
    *   `update_time` (DATETIME, 更新时间)

## 三、 分步开发计划

为了保证开发过程清晰、可控，我们将开发分为以下几个阶段：

### 阶段一：项目初始化与基础设施搭建
1.  **数据库准备**：在 MySQL 8 中创建数据库 `daily_tracker` 及上述四张表。
2.  **后端初始化**：使用 Spring Initializr 生成 Spring Boot项目结构，引入依赖。
3.  **前端初始化**：搭建 Vue 3 + Vite 项目，安装必要组件库。

### 阶段二：后端核心业务开发
1.  **代码生成**：开发 Entity、Mapper、Service、Controller。
2.  **API 实现**：实现四个模块的 CRUD 接口。

### 阶段三：前端基础结构设计
1.  **布局与路由**：搭建前端布局，配置路由。
2.  **网络请求封装**：使用 Axios 封装 HTTP 请求。

### 阶段四：前端业务模块开发
分别开发每日计划、摘录、记账和总结页面的界面和联调。

### 阶段五：联调与优化
完善 UI 体验，修复 Bug。
