# ERP 系统部署上线指南

本系统为前后端分离：**后端 Spring Boot（Java）** + **前端 Vue3（Vite）** + **MySQL**。按以下步骤即可部署上线。

---

## 一、环境要求

| 环境 | 版本要求 |
|------|----------|
| JDK | 1.8+ |
| MySQL | 5.7+ 或 8.0+ |
| Node.js | 16+（仅构建前端时需要） |
| Nginx | 可选，用于托管前端并反向代理后端 |

---

## 二、数据库准备

1. **安装 MySQL**，并创建数据库与用户：

```sql
CREATE DATABASE erp DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'erp'@'%' IDENTIFIED BY '你的数据库密码';
GRANT ALL PRIVILEGES ON erp.* TO 'erp'@'%';
FLUSH PRIVILEGES;
```

2. **执行建表与初始数据**（在项目根目录下，按顺序执行）：

```bash
mysql -u erp -p erp < sql/schema.sql
mysql -u erp -p erp < sql/init_data.sql
```

若有其他迁移脚本（如 `migration_*.sql`），按需执行。

---

## 三、后端部署

1. **打包**（在项目根目录下）：

```bash
cd backend
mvn clean package -DskipTests
```

生成的 jar 位于：`backend/target/erp-backend-1.0.0.jar`。

2. **配置生产环境**  
   使用 `application-prod.yml`，并通过环境变量传入敏感信息（推荐）：

```bash
export DB_HOST=你的MySQL主机
export DB_PORT=3306
export DB_NAME=erp
export DB_USER=erp
export DB_PASSWORD=你的数据库密码
export JWT_SECRET=请设置一个足够长的随机字符串
```

3. **启动后端**：

```bash
java -jar backend/target/erp-backend-1.0.0.jar --spring.profiles.active=prod
```

或一行命令直接传参（不推荐在脚本中写密码，仅示例）：

```bash
java -jar backend/target/erp-backend-1.0.0.jar --spring.profiles.active=prod \
  --spring.datasource.url="jdbc:mysql://服务器IP:3306/erp?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai" \
  --spring.datasource.username=erp \
  --spring.datasource.password=你的密码 \
  --jwt.secret=你的JWT密钥
```

4. **验证**：访问 `http://服务器IP:8080/api/doc.html`（若生产开启 Knife4j）或 `http://服务器IP:8080/api/` 看是否有响应。

---

## 四、前端部署

前端需要先构建成静态文件，再通过 Nginx 或其它 Web 服务器对外提供。

### 4.1 构建

在项目根目录下：

```bash
cd frontend
npm ci
npm run build
```

构建产物在 `frontend/dist` 目录。

### 4.2 使用 Nginx 托管（推荐）

1. 将 `frontend/dist` 下所有文件上传到服务器，例如：`/var/www/erp/`。

2. 配置 Nginx：前端页面由 Nginx 提供，`/api` 请求转发到后端：

```nginx
server {
    listen 80;
    server_name 你的域名或服务器IP;
    root /var/www/erp;
    index index.html;

    location / {
        try_files $uri $uri/ /index.html;
    }

    location /api/ {
        proxy_pass http://127.0.0.1:8080/api/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```

3. 重载 Nginx：`nginx -s reload`。

此时访问 `http://你的域名或IP` 即可使用系统，前端会通过 `/api` 访问后端。

### 4.3 后端同机托管前端（可选）

若不想单独装 Nginx，可将前端构建产物放到 Spring Boot 的静态资源目录，由后端一起提供页面（需在项目中增加静态资源配置）。一般更推荐用 Nginx 托管前端并反向代理 `/api`。

---

## 五、生产环境注意点

1. **数据库**  
   - 使用独立账号、强密码，不要用 root。  
   - 生产环境连接建议开启 SSL（在 `application-prod.yml` 中已预留 `useSSL=true`，按需调整）。

2. **JWT**  
   - 必须修改 `JWT_SECRET` 为随机长字符串，不要使用默认值。

3. **Knife4j**  
   - 生产默认关闭接口文档（`KNIFE4J_ENABLE=false`），避免接口暴露。

4. **HTTPS**  
   - 正式上线建议用 Nginx 配置 SSL（如 Let’s Encrypt），并让前端通过 `https` 访问。

5. **进程守护**  
   - 可用 systemd 或 supervisor 管理后端进程，保证崩溃后自动重启；Nginx 一般由系统或运维脚本管理。

---

## 六、部署检查清单

- [ ] MySQL 已创建库、用户，并执行 `schema.sql`、`init_data.sql`
- [ ] 后端使用 `application-prod.yml` 并设置好 DB、JWT 等环境变量
- [ ] 后端 jar 能正常启动并连上数据库
- [ ] 前端已执行 `npm run build`，并将 `dist` 部署到 Nginx（或其它方式）
- [ ] Nginx 中 `/api` 已反向代理到后端 8080
- [ ] 浏览器能打开登录页并完成登录、访问各功能模块

按上述步骤操作即可完成从零到上线的部署。
