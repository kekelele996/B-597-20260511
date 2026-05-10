# 📝 备忘录 Web 应用

一个基于 Vue3 + Spring Boot 的前后端分离备忘录应用，支持响应式布局，使用 Docker Compose 一键部署。

## 🏗️ 项目结构

```
taskId597/
├── frontend/                # 前端项目
│   ├── src/
│   │   ├── api/            # API 接口
│   │   ├── components/     # 组件
│   │   ├── views/          # 页面
│   │   ├── types/          # TypeScript 类型
│   │   └── assets/         # 静态资源
│   ├── Dockerfile
│   └── package.json
├── backend/                 # 后端项目
│   ├── src/main/java/
│   │   └── com/memo/
│   │       ├── controller/ # 控制器层
│   │       ├── service/    # 服务层
│   │       ├── repository/ # 数据访问层
│   │       ├── entity/     # 实体类
│   │       └── config/     # 配置类
│   ├── Dockerfile
│   └── pom.xml
├── mysql/
│   └── init.sql            # 数据库初始化脚本
├── docker-compose.yml      # Docker Compose 配置
└── README.md
```

## 🛠️ 技术栈

### 前端
- **框架**: Vue 3 + Composition API
- **构建工具**: Vite
- **语言**: TypeScript
- **HTTP 客户端**: Axios
- **包管理**: npm

### 后端
- **框架**: Spring Boot 2.7.x
- **语言**: Java 8 (JDK 1.8)
- **数据库访问**: Spring Data JPA
- **API 风格**: RESTful

### 数据库
- **MySQL**: 8.0

### 部署
- **容器化**: Docker + Docker Compose

## 🚀 快速开始

### 前置要求

- Docker Desktop (Windows/Mac) 或 Docker Engine + Docker Compose (Linux)
- 确保以下端口未被占用：
  - `3000` - 前端服务
  - `8000` - 后端服务
  - `3306` - MySQL 数据库

### 一键启动

```bash
# 克隆或进入项目目录
cd taskId597

# 一键启动所有服务
docker compose up --build

# 后台运行
docker compose up --build -d
```

### 访问应用

- **前端页面**: http://localhost:3000
- **后端API**: http://localhost:8000
- **API 文档**: http://localhost:8000/api/memos

### 停止服务

```bash
# 停止并删除容器
docker compose down

# 停止并删除容器及数据卷（会清空数据库）
docker compose down -v
```

## 📡 API 接口

### 备忘录接口

| 方法 | 路径 | 描述 |
|------|------|------|
| GET | `/api/memos` | 获取所有备忘录 |
| GET | `/api/memos/{id}` | 获取单个备忘录 |
| POST | `/api/memos` | 创建备忘录 |
| PUT | `/api/memos/{id}` | 更新备忘录 |
| DELETE | `/api/memos/{id}` | 删除备忘录 |
| PATCH | `/api/memos/{id}/toggle` | 切换完成状态 |

### 请求/响应示例

**创建备忘录**
```json
POST /api/memos
{
  "title": "购物清单",
  "content": "牛奶、面包、鸡蛋",
  "color": "#FFE066"
}
```

**响应**
```json
{
  "id": 1,
  "title": "购物清单",
  "content": "牛奶、面包、鸡蛋",
  "color": "#FFE066",
  "completed": false,
  "createdAt": "2026-01-21T10:00:00",
  "updatedAt": "2026-01-21T10:00:00"
}
```

## 🔧 开发模式

### 前端单独开发

```bash
cd frontend
npm install
npm run dev
```

### 后端单独开发

```bash
cd backend
./mvnw spring-boot:run
```

## 📦 数据库

### 表结构

```sql
CREATE TABLE memo (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    content TEXT,
    color VARCHAR(20) DEFAULT '#ffffff',
    completed BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
```

### 数据库连接信息

- **主机**: localhost (或 mysql 在 Docker 网络中)
- **端口**: 3306
- **数据库名**: memo_db
- **用户名**: memo_user
- **密码**: memo_password

## 🐳 Docker 配置说明

### 服务说明

| 服务 | 端口映射 | 说明 |
|------|----------|------|
| frontend | 3000:80 | Nginx 托管前端静态资源 |
| backend | 8000:8000 | Spring Boot 应用 |
| mysql | 3306:3306 | MySQL 数据库 |

### 健康检查

所有服务都配置了健康检查，确保启动顺序正确：
1. MySQL 先启动并就绪
2. Backend 等待 MySQL 就绪后启动
3. Frontend 最后启动

## ⚠️ 注意事项

1. **首次启动较慢**: 首次启动需要下载依赖和构建镜像，请耐心等待
2. **数据持久化**: MySQL 数据存储在 Docker Volume 中，删除容器不会丢失数据
3. **清空数据**: 使用 `docker compose down -v` 会清空所有数据

## 📄 许可证

MIT License
