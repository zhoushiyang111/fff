# 瓜果管理系统（Vue + Spring Boot，无数据库）

一个小体量的前后端分离示例项目：
- 前端：Vue 3 + Vite
- 后端：Spring Boot 3
- 数据存储：后端内存 `ConcurrentHashMap`（重启后数据重置）

## 功能

- 瓜果列表查询
- 新增瓜果
- 编辑瓜果
- 删除瓜果

字段：`id`、`name`（名称）、`category`（分类）、`price`（单价）、`stock`（库存）

## 项目结构

```text
backend/   Spring Boot API
frontend/  Vue 页面
```

## 启动方式

### 1) 启动后端

```bash
cd backend
mvn spring-boot:run
```

默认地址：`http://localhost:8080`

接口基地址：`http://localhost:8080/api/fruits`

### 2) 启动前端

```bash
cd frontend
npm install
npm run dev
```

默认地址：`http://localhost:5173`

## 说明

- 本项目不使用数据库，适合课程作业、小型演示、快速原型。
- 若你的 Maven 版本过低，可能无法编译 Spring Boot 3（建议 Maven >= 3.6.3）。
