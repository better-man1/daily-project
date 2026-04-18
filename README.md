# Antigravity Daily Tracker (个人日常追踪系统)

![Version](https://img.shields.io/badge/version-1.0.0-blue.svg)
![License](https://img.shields.io/badge/license-MIT-green.svg)

**Antigravity Daily Tracker** 是一个全方位的个人效能管理系统，旨在通过任务规划、财务追踪、灵感记录与 AI 驱动的深度反思，帮助用户摆脱生活的“重力”，实现持续的自我进化。

---

## 🌟 核心功能

### 1. 📅 任务与计划 (Daily Plan)
*   **任务编排**：支持设置任务优先级、分类、时间区间及子任务。
*   **循环任务**：支持日、周、月维度的任务自动循环。
*   **日历联动**：通过月度视图直观掌控全月进度。

### 2. 💰 财务管家 (Accounting)
*   **收支记录**：精细化的支出与收入分类管理。
*   **可视化分析**：通过图表洞察消费习惯，优化个人财务健康。

### 3. ✍️ 思考与记录 (Summary & Excerpt)
*   **每日复盘**：结合心情指数的日记功能，记录当下的感悟。
*   **灵感摘录**：快速保存阅读、工作中的精彩片段与金句。

### 4. 🎯 目标管理 (Goal Tracking)
*   **量化进度**：设定长期目标并进行数值化的进度追踪。
*   **成就驱动**：直观展示目标达成状态，提升执行动力。

### 5. 🤖 AI 智能助手
*   **实时建议**：基于当前任务与习惯，AI 提供智能化的优化策略。
*   **数据洞察**：AI 辅助分析行为模式，提供深度反馈。

---

## 🛠️ 技术栈

### 后端 (Backend)
- **核心框架**: Java 17 + Spring Boot 3.x
- **数据库**: MySQL 8.0
- **持久层**: MyBatis-Plus / Spring Data JPA
- **构建工具**: Maven

### 前端 (Frontend)
- **框架**: Vue 3 (Composition API)
- **语言**: TypeScript
- **UI 组件库**: Element Plus
- **样式**: Tailwind CSS
- **构建工具**: Vite
- **图表**: ECharts / V-Charts

---

## 🚀 快速开始

### 1. 数据库配置
1. 执行根目录下的 `schema.sql` 初始化数据库表结构。
2. 修改 `backend/src/main/resources/application.properties` 中的数据库连接信息。

### 2. 后端启动
```bash
cd backend
mvn clean install
mvn spring-boot:run
```

### 3. 前端启动
```bash
cd frontend
npm install
npm run dev
```
访问：`http://localhost:5173`

---

## 📅 路线图 (Roadmap)

- [ ] **番茄钟集成**: 深度集成任务与专注时间管理。
- [ ] **习惯打卡**: 加入 GitHub 风格的贡献热力图追踪习惯。
- [ ] **多媒体支持**: 支持在总结与账单中上传图片与语音。
- [ ] **自动周报**: AI 自动提取一周核心数据并生成复盘报告。

---

## 📄 开源协议
本项目采用 [MIT License](LICENSE) 协议。
