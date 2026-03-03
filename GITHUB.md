# 将项目上传到 GitHub

按以下步骤即可把本 ERP 项目推送到 GitHub。

---

## 一、前提

- 已安装 [Git](https://git-scm.com/)
- 已注册 [GitHub](https://github.com/) 账号

---

## 二、在 GitHub 上创建仓库

1. 登录 GitHub，点击右上角 **“+”** → **“New repository”**。
2. 填写：
   - **Repository name**：例如 `erp-system` 或 `chy-bishe`。
   - **Description**（可选）：例如“企业资源管理系统”。
   - 选择 **Public**。
   - **不要**勾选 “Add a README file” / “Add .gitignore”（本地已有）。
3. 点击 **“Create repository”**。  
   创建后会看到仓库地址，例如：`https://github.com/你的用户名/erp-system.git`。

---

## 三、在本地初始化并推送到 GitHub

在**项目根目录**（与 `backend`、`frontend`、`sql` 同级）打开终端，依次执行：

```bash
# 1. 初始化 Git 仓库
git init

# 2. 添加所有文件（.gitignore 会排除 node_modules、target 等）
git add .

# 3. 首次提交
git commit -m "Initial commit: ERP 企业资源管理系统"

# 4. 设置主分支名为 main（与 GitHub 默认一致）
git branch -M main

# 5. 添加远程仓库（把下面的地址换成你自己的仓库地址）
git remote add origin https://github.com/你的用户名/你的仓库名.git

# 6. 推送到 GitHub
git push -u origin main
```

第 6 步会提示输入 GitHub 用户名和密码。  
**注意**：GitHub 已不再支持账号密码，需使用 **Personal Access Token（PAT）** 作为密码：

- 打开 GitHub → **Settings** → **Developer settings** → **Personal access tokens** → **Tokens (classic)**。
- **Generate new token**，勾选 `repo`，生成后复制 token。
- 在 `git push` 时，**密码处粘贴该 token**。

若已配置 SSH 密钥，可改用 SSH 地址：

```bash
git remote add origin git@github.com:你的用户名/你的仓库名.git
git push -u origin main
```

---

## 四、之后日常更新到 GitHub

修改代码后，在项目根目录执行：

```bash
git add .
git commit -m "简要说明本次修改"
git push
```

---

## 五、说明

- 项目根目录下的 **`.gitignore`** 已配置忽略：
  - 后端：`target/`、`.idea/` 等
  - 前端：`node_modules/`、`dist/` 等
  - 本地环境与敏感配置：`.env`、`application-local.yml` 等  
  这些不会上传到 GitHub，避免仓库过大和泄露配置。

- **数据库密码、JWT 密钥**等只应放在本地或服务器环境变量中，不要写进仓库里的配置并提交。

- 若仓库已存在（例如在网页上建了 README），可先执行 `git pull origin main --allow-unrelated-histories` 再 `git push`，或按 GitHub 页面的提示操作。

完成以上步骤后，项目就会出现在你的 GitHub 仓库中。
