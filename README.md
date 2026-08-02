# 大学生学籍管理系统

一个基于 **Vue 3 + Spring Boot + MySQL** 的前后端分离大学生学籍管理系统，支持学生档案、专业班级、课程成绩、学籍异动、奖惩记录、毕业管理和统计分析等功能。

## 一、项目功能

- 用户登录与密码重置
- 管理员、教务人员、学生三类角色
- 学生基本信息管理
- 专业与班级管理
- 课程与成绩管理
- 学籍异动申请与审核
- 奖励、处分记录管理
- 毕业信息管理
- 学籍档案查询
- 数据统计与图表展示
- Excel/CSV 学生信息批量导入
- 学生个人信息与成绩查询

## 二、技术栈

### 前端

- Vue 3
- Vite
- Vue Router
- Pinia
- Element Plus
- Axios
- ECharts
- ExcelJS / SheetJS

### 后端

- Java 17
- Spring Boot 3
- Spring Web
- Spring Data JPA
- Jakarta Validation
- Apache POI
- Maven

### 数据库

- MySQL 8.0
- 数据库名称：`JWGL`

## 三、项目结构

```text
University-Student-Status-Management-System/
├── backend/                         # Spring Boot 后端项目
│   ├── pom.xml
│   ├── uploads/                     # 上传文件目录
│   └── src/main/
│       ├── java/com/example/studentstatus/
│       │   ├── common/              # 通用返回结构
│       │   ├── config/              # 跨域、静态资源等配置
│       │   ├── controller/          # 控制器
│       │   ├── dto/                 # 数据传输对象
│       │   ├── entity/              # JPA 实体
│       │   ├── repository/          # 数据访问层
│       │   ├── service/             # 业务逻辑层
│       │   └── Application.java     # 后端启动类
│       └── resources/
│           └── application.yml      # 后端配置文件
├── database/
│   └── JWGL_mysql.sql               # 数据库初始化脚本
├── frontend/                        # Vue 前端项目
│   ├── package.json
│   ├── vite.config.js               # Vite 和代理配置
│   └── src/
│       ├── api/                     # API 请求封装
│       ├── components/              # 公共组件
│       ├── router/                  # 路由
│       ├── stores/                  # Pinia 状态管理
│       ├── styles/                  # 全局样式
│       └── views/                   # 页面
└── 图和报告/                        # 数据模型、流程图和课程设计报告
```

## 四、运行环境

建议使用以下版本：

| 环境    | 建议版本   |
| ------- | ---------- |
| JDK     | 17 或更高  |
| Maven   | 3.8 或更高 |
| Node.js | 18 或更高  |
| npm     | 9 或更高   |
| MySQL   | 8.0        |

可以使用以下命令检查环境：

```bash
java -version
mvn -version
node -v
npm -v
mysql --version
```

## 五、下载项目

```bash
git clone https://github.com/yo7-yo/University-Student-Status-Management-System.git
cd University-Student-Status-Management-System
```

## 六、配置说明

### 6.1 创建并导入数据库

项目已经提供数据库初始化脚本：

```text
database/JWGL_mysql.sql
```

#### 命令行导入

```bash
mysql -u root -p < database/JWGL_mysql.sql
```

执行命令后输入 MySQL 密码。

#### 使用数据库工具导入

也可以使用以下工具打开并执行 `database/JWGL_mysql.sql`：

- Navicat
- DataGrip
- MySQL Workbench
- IDEA Database

初始化脚本会创建并使用 `JWGL` 数据库，并写入演示数据。

可以登录 MySQL 检查数据库是否创建成功：

```sql
SHOW DATABASES;
USE JWGL;
SHOW TABLES;
```

### 6.2 配置后端数据库连接

打开配置文件：

```text
backend/src/main/resources/application.yml
```

将数据库用户名和密码修改为本机 MySQL 的配置：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/JWGL?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: root
    password: your_mysql_password
    driver-class-name: com.mysql.cj.jdbc.Driver
```

配置项说明：

| 配置项           | 说明             |
| ---------------- | ---------------- |
| `localhost`      | MySQL 服务器地址 |
| `3306`           | MySQL 默认端口   |
| `JWGL`           | 项目数据库名称   |
| `username`       | MySQL 用户名     |
| `password`       | MySQL 密码       |
| `serverTimezone` | MySQL 时区设置   |

例如，本机 MySQL 用户名为 `root`，密码为 `123456`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/JWGL?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: root
    password: 123456
```

> 请勿将真实数据库密码提交到公开仓库。部署时建议使用环境变量或外部配置文件保存敏感信息。

### 6.3 配置后端端口

后端默认端口通常为 `8080`。

如需修改端口，可在 `application.yml` 中添加或修改：

```yaml
server:
  port: 8080
```

例如将端口改为 `8090`：

```yaml
server:
  port: 8090
```

修改后端端口后，需要同步修改前端代理配置。

### 6.4 配置 JPA

推荐在 `application.yml` 中保留以下配置：

```yaml
spring:
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: false
    properties:
      hibernate:
        format_sql: true
```

配置说明：

| 配置项             | 说明                       |
| ------------------ | -------------------------- |
| `ddl-auto: update` | 根据实体类更新数据库表结构 |
| `show-sql`         | 是否在控制台打印 SQL       |
| `format_sql`       | 是否格式化输出 SQL         |

数据库结构已由 SQL 脚本创建时，不建议在生产环境使用 `create` 或 `create-drop`，否则可能导致数据丢失。

### 6.5 配置文件上传

系统中的学籍异动证明材料等文件默认保存在：

```text
backend/uploads/
```

可在 `application.yml` 中设置上传大小限制：

```yaml
spring:
  servlet:
    multipart:
      max-file-size: 10MB
      max-request-size: 10MB
```

请确保后端程序对上传目录具有读写权限。

Windows 示例：

```text
backend\uploads\
```

Linux/macOS 示例：

```text
backend/uploads/
```

若部署到服务器，建议将上传目录改为绝对路径或对象存储，并定期备份文件。

### 6.6 配置前端代理

打开文件：

```text
frontend/vite.config.js
```

开发环境下，前端通过 Vite 代理访问后端。典型配置如下：

```javascript
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      },
      '/uploads': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
})
```

配置说明：

| 配置         | 作用               |
| ------------ | ------------------ |
| `port: 5173` | 前端开发服务器端口 |
| `/api`       | 后端业务接口代理   |
| `/uploads`   | 上传文件访问代理   |
| `target`     | 后端服务地址       |

若后端端口改为 `8090`，需要修改为：

```javascript
target: 'http://localhost:8090'
```

### 6.7 配置前端 API 地址

项目开发环境通常通过 `/api` 相对路径发送请求，例如：

```javascript
axios.create({
  baseURL: '/api'
})
```

使用相对路径时，请保持 `vite.config.js` 中的代理配置正确。

生产环境部署时，可以通过 Nginx 将 `/api` 转发到后端，避免在源码中写死服务器地址。

### 6.8 跨域配置

如果前端不使用 Vite 代理，而是直接请求后端地址，例如：

```text
http://localhost:8080/api
```

后端需要允许前端地址跨域访问：

```text
http://localhost:5173
```

开发环境建议优先使用 Vite 代理。部署环境建议通过 Nginx 统一转发前后端请求。

## 七、启动项目

### 7.1 启动后端

进入后端目录：

```bash
cd backend
```

启动项目：

```bash
mvn spring-boot:run
```

启动成功后，后端默认地址为：

```text
http://localhost:8080
```

也可以先打包：

```bash
mvn clean package
```

再运行生成的 JAR 文件：

```bash
java -jar target/student-status-system-1.0.0.jar
```

### 7.2 启动前端

新开一个终端，进入前端目录：

```bash
cd frontend
```

安装依赖：

```bash
npm install
```

启动开发服务器：

```bash
npm run dev
```

启动成功后访问：

```text
http://localhost:5173
```

## 八、推荐启动顺序

建议按照以下顺序启动：

1. 启动 MySQL。
2. 导入 `database/JWGL_mysql.sql`。
3. 修改后端 `application.yml`。
4. 启动 Spring Boot 后端。
5. 安装前端依赖。
6. 启动 Vue 前端。
7. 浏览器访问 `http://localhost:5173`。

## 九、演示账号

数据库脚本包含演示账号，默认密码为：

```text
x123456
```

| 角色     | 账号示例 | 密码      |
| -------- | -------- | --------- |
| 管理员   | `A001`   | `x123456` |
| 教务人员 | `W002`   | `x123456` |
| 学生     | `S001`   | `x123456` |

首次登录后建议及时修改默认密码。

## 十、学生信息批量导入

学生管理模块支持以下文件格式：

- `.csv`
- `.xlsx`
- `.xls`

导入文件第一行为表头，字段顺序如下：

| 序号 | 字段     |
| ---- | -------- |
| 1    | 学号     |
| 2    | 姓名     |
| 3    | 性别     |
| 4    | 身份证号 |
| 5    | 专业     |
| 6    | 班级     |
| 7    | 出生日期 |
| 8    | 入学日期 |
| 9    | 政治面貌 |
| 10   | 学籍状态 |
| 11   | 联系电话 |
| 12   | 家庭住址 |
| 13   | 宿舍号   |

日期建议使用：

```text
YYYY-MM-DD
```

支持的学籍状态包括：

```text
在籍、休学、结业、毕业、退学
```

## 十一、主要接口

所有后端业务接口统一使用 `/api` 前缀。

| 接口前缀              | 功能           |
| --------------------- | -------------- |
| `/api/auth`           | 登录与密码重置 |
| `/api/students`       | 学生信息管理   |
| `/api/status-changes` | 学籍异动管理   |
| `/api/rewards`        | 奖惩管理       |
| `/api/majors`         | 专业管理       |
| `/api/classes`        | 班级管理       |
| `/api/courses`        | 课程管理       |
| `/api/sc`             | 选课与成绩管理 |
| `/api/graduations`    | 毕业管理       |
| `/api/statistics`     | 数据统计       |
| `/api/users`          | 用户管理       |

## 十二、前端常用命令

```bash
# 安装依赖
npm install

# 启动开发环境
npm run dev

# 构建生产版本
npm run build

# 预览生产构建
npm run preview
```

构建结果位于：

```text
frontend/dist/
```

## 十三、常见问题

### 13.1 后端提示数据库连接失败

检查以下内容：

- MySQL 服务是否已经启动
- 数据库名称是否为 `JWGL`
- 用户名和密码是否正确
- MySQL 端口是否为 `3306`
- 是否已经执行数据库初始化脚本
- JDBC 地址中的时区参数是否正确

### 13.2 浏览器请求接口出现 404

检查：

- 后端是否已经启动
- 后端端口是否为 `8080`
- 前端请求路径是否以 `/api` 开头
- `vite.config.js` 中的代理地址是否正确

### 13.3 前端出现网络错误

检查浏览器开发者工具中的 Network 面板，并确认：

```text
http://localhost:5173
```

和：

```text
http://localhost:8080
```

都能正常访问。

### 13.4 上传文件失败

检查：

- `backend/uploads/` 目录是否存在
- 程序是否具有目录写入权限
- 文件大小是否超过限制
- 前端 `/uploads` 代理是否正确
- 后端静态资源映射是否正确

### 13.5 端口被占用

Windows 查询端口：

```bash
netstat -ano | findstr :8080
```

Linux/macOS 查询端口：

```bash
lsof -i :8080
```

可以关闭占用端口的程序，或修改后端及前端端口配置。

## 十四、生产环境部署建议

- 使用 Nginx 部署前端静态文件
- 使用 Nginx 反向代理 `/api` 和 `/uploads`
- 使用环境变量保存数据库密码
- 使用 BCrypt 等算法加密密码
- 接入 Spring Security 和 JWT
- 配置 HTTPS
- 将上传文件保存到独立目录或对象存储
- 定期备份数据库和上传文件
- 禁用或修改默认账号
- 限制数据库远程访问权限

一个简单的 Nginx 代理示例：

```nginx
server {
    listen 80;
    server_name localhost;

    root /var/www/student-status/dist;
    index index.html;

    location / {
        try_files $uri $uri/ /index.html;
    }

    location /api/ {
        proxy_pass http://127.0.0.1:8080/api/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }

    location /uploads/ {
        proxy_pass http://127.0.0.1:8080/uploads/;
    }
}
```

## 十五、后续优化方向

- 接入 Spring Security
- 增加 JWT 身份认证
- 使用 BCrypt 加密密码
- 增加 Swagger / OpenAPI 文档
- 增加操作日志与审计功能
- 增加单元测试和接口测试
- 增加 Docker Compose 一键部署
- 优化大数据量分页和批量导入
- 增加数据库自动备份
- 将上传文件迁移至对象存储

## 十六、项目贡献者

本项目由以下三位成员共同完成：

| GitHub 账号 | 身份 |
| ----------- | ---- |
| [yo7-yo](https://github.com/yo7-yo) | 项目贡献者 |
| [xiaoyi8883](https://github.com/xiaoyi8883) | 项目贡献者 |
| [yuriyy1239-a11y](https://github.com/yuriyy1239-a11y) | 项目贡献者 |

感谢每一位成员在项目设计、开发与完善过程中作出的贡献。

## 十七、贡献指南

欢迎提交 Issue 和 Pull Request。

提交代码前建议执行：

```bash
cd frontend
npm run build

cd ../backend
mvn clean package
```

---

如果这个项目对你有帮助，欢迎为项目点一个 Star。
