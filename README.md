# 企业资源管理系统

基于 Spring Boot + Vue 3 的前后端分离项目，支持多角色权限、采购/销售/库存/资金管理及经营看板。

## 技术栈

- **后端**: JDK 1.8、Spring Boot 2.7、MyBatis、MySQL、JWT
- **前端**: Vue 3、Vite、Element Plus、Pinia、Axios、ECharts
- **样式**: 专业蓝灰配色（无橙/紫）

## 快速启动

### 1. 数据库

- 创建数据库：`CREATE DATABASE erp DEFAULT CHARACTER SET utf8mb4;`
- 执行建表：`mysql -u root -p erp < sql/schema.sql`
- 执行初始化（角色、菜单等）：`mysql -u root -p erp < sql/init_data.sql`
- （可选）执行种子数据（管理员、字典、参数、供应商/客户/商品/仓库/采购/销售/库存/资金等演示数据，便于各接口有数据展示）：`mysql -u root -p erp < sql/seed_data.sql`

### 2. 后端

```bash
cd backend
# 修改 src/main/resources/application.yml 中的数据库账号密码
mvn spring-boot:run
```

- 端口：`8080`，上下文：`/api`
- 首次启动会自动创建管理员：**用户名 `admin`，密码 `admin123`**（若不存在）

### 3. 前端

```bash
cd frontend
npm install
npm run dev
```

- 访问：http://localhost:5173
- 登录后即可使用工作台、用户管理、角色管理、供应商、经营看板等。

## 项目结构

```
├── backend/                 # Spring Boot 后端
│   ├── src/main/java/com/erp/
│   │   ├── common/          # 统一响应、异常
│   │   ├── config/          # 配置、初始化
│   │   ├── controller/      # 接口
│   │   ├── entity/          # 实体
│   │   ├── mapper/          # MyBatis Mapper
│   │   ├── service/         # 业务
│   │   ├── util/             # 工具（JWT、密码）
│   │   ├── vo/               # 请求/响应 VO
│   │   └── interceptor/      # 登录拦截
│   └── src/main/resources/mapper/
├── frontend/                # Vue 3 前端
│   ├── src/
│   │   ├── api/              # 接口封装
│   │   ├── layout/           # 布局
│   │   ├── router/           # 路由
│   │   ├── stores/           # Pinia
│   │   ├── styles/           # 主题
│   │   └── views/            # 页面
│   └── vite.config.js        # 代理 /api -> 8080
├── sql/
│   ├── schema.sql            # 建表
│   ├── init_data.sql         # 角色、菜单等
│   └── seed_data.sql         # 可选种子/演示数据（含业务示例）
└── docs/
    └── DEVELOPMENT_TASKS.md  # 开发任务清单
```

## 已实现功能概览

- **认证**: 登录、JWT、获取用户信息与动态菜单
- **系统**: 用户、角色、菜单、部门、数据字典、参数配置、操作日志、消息通知（接口就绪）
- **基础**: 供应商、客户、商品分类、商品、仓库（供应商/用户管理已做完整 CRUD 示例）
- **业务**: 采购订单、销售订单、库存查询、资金账户（后端 CRUD 就绪，前端部分为占位）
- **看板**: 销售额、采购额、库存成本、客户排行、销售趋势图

按 `docs/DEVELOPMENT_TASKS.md` 可继续扩展各模块页面与业务逻辑。
