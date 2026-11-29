# JavaEE8Project Docker 部署手册

本文档面向**没有参与开发**的接手人：从零开始，按顺序执行即可在本机把「学生成绩管理系统」跑起来。
所有命令均在 **Windows + PowerShell（或 cmd）** 下验证通过，验证时间 2026-11-29。

---

## 0. 这套东西是什么

| 项 | 值 |
| --- | --- |
| 应用 | JavaEE8Project 学生成绩管理系统（Servlet + JSP + JDBC，MVP 分层） |
| 构建产物 | `JavaEE8Project.war`（约 4.2 MB） |
| 运行容器 1 | `javaee8-app`：Tomcat 9.0.124 + JDK 11，暴露 **8080** |
| 运行容器 2 | `javaee8-mysql`：MySQL 8.0，宿主机端口 **3307** → 容器 3306 |
| 访问地址 | http://localhost:8080/JavaEE8Project/login |
| 默认账号 | `admin` / `123456` |
| 数据卷 | `javaee8project_javaee8-mysql-data`（MySQL 数据持久化） |

容器内的应用连的是 **mysql 这个服务名**，不是 `127.0.0.1`。这一步由 `Dockerfile` 在构建时替换 `db.properties` 完成，源码不需要改。

---

## 1. 环境前提

### 1.1 必需

1. **Windows 10/11 或支持 WSL2 的系统**，已开启虚拟化（BIOS 中 Intel VT-x / AMD-V）。
2. **Docker Desktop**（含 Docker Engine + Docker Compose v2）。
   - 本机验证版本：Docker Engine `29.8.1`、Docker Compose `v5.5.1`。
   - 安装后必须确认 **Docker Desktop 正在运行**（任务栏鲸鱼图标常亮、无 "Docker Desktop starting"）。
3. **项目源码**：整个 `JavaEE8Project` 目录（含 `src/`、`pom.xml`、`sql/init.sql`、`Dockerfile`、`.dockerignore`、`docker-compose.yml`）。

### 1.2 可选（仅本机手动构建/调试时用）

- JDK 11、Maven 3.8.x、Tomcat 9.0.124、MySQL 8.0。
- 走 Docker 时**不需要**在本机安装上面这些，容器里自带。

### 1.3 关键前置检查

打开 PowerShell，执行：

```powershell
docker --version
docker compose version
docker info --format '{{.ServerVersion}}'
```

三条都有正常输出才算环境就绪。若 `docker info` 报
`failed to connect to the docker API at npipe:////./pipe/dockerDesktopLinuxEngine`
说明 Docker Desktop 没起来，先启动它并等 30~60 秒。

### 1.4 镜像加速（国内网络几乎必做）

默认直连 Docker Hub 在国内经常拉不动。本项目**没有**改你的 `daemon.json`，而是用 `ARG REGISTRY` 在 Dockerfile / compose 里做前缀替换，默认值：

```
docker.m.daocloud.io/library/
```

已验证可用的加速源（2026-11-29 实测）：

| 加速源前缀 | 实测 |
| --- | --- |
| `docker.m.daocloud.io/library/` | 可用（首选） |
| `docker.1ms.run/library/` | 可用 |
| `hub.rat.dev/library/` | 可用 |
| `docker.io`（直连） | 超时不可用 |

> 如果 `C:\Users\<你的用户名>\.docker\daemon.json` 里配了 `docker.mirrors.ustc.edu.cn`、`hub-mirror.c.163.com` 这类**已失效**的镜像地址，把镜像源改走后会出现 `no such host` 报错。本项目的做法是绕开 daemon 级镜像源，只用 `REGISTRY` 前缀，所以不用动 `daemon.json`。

---

## 2. 一条命令启动（推荐路径）

```powershell
cd C:\Users\lenovo\IdeaProjects\JavaEE8Project
docker compose up -d --build
```

首次执行会做三件事：拉基础镜像 → 构建 WAR → 启动 MySQL + Tomcat。首次约 7~15 分钟（视网速），之后有缓存基本秒级。

预期输出（节选）：

```
[+] Building ...
#14 [build 6/6] RUN sed -i ... && mvn -B -q -DskipTests package && ls -lh target/JavaEE8Project.war
#14 124.2 -rw-r--r-- 1 root root 4.2M Nov 29 10:32 target/JavaEE8Project.war
...
 Image javaee8project:1.0 Built
[+] up 2/2
 ✓ Container javaee8-mysql Healthy
 ✓ Container javaee8-app     Running
```

等 MySQL 变成 `healthy` 后（`depends_on` 已配 `condition: service_healthy`，通常 30 秒内），应用才启动。

---

## 3. 分步执行（想看清每一步时用）

### 3.1 构建镜像

```powershell
cd C:\Users\lenovo\IdeaProjects\JavaEE8Project
docker build -t javaee8project:1.0 `
  --build-arg REGISTRY=docker.m.daocloud.io/library/ `
  --build-arg DB_HOST=mysql `
  .
```

`Dockerfile` 是两阶段构建：

1. **构建阶段** `maven:3.8.8-eclipse-temurin-11`：先只拷贝 `pom.xml` 跑 `dependency:go-offline`（依赖层可缓存），再拷 `src/`，用 `sed` 把 `db.properties` 里的 `127.0.0.1:3306` 换成 `${DB_HOST}:3306`，然后 `mvn -DskipTests package` 产出 WAR。
2. **运行阶段** `tomcat:9.0.124-jdk11-temurin`：清空 `webapps/`，只放入 `JavaEE8Project.war`，`CMD ["catalina.sh","run"]`。

> 若报 `failed to resolve source metadata for docker.io/docker/dockerfile:1`，检查 Dockerfile 第一行是否残留 `# syntax=docker/dockerfile:1`。该指令会强制联网拉 Dockerfile 前端镜像，走失效镜像源时必失败，本项目已删除该行。

### 3.2 启动 MySQL

```powershell
docker run -d --name javaee8-mysql-unit `
  -e MYSQL_ROOT_PASSWORD=123456 `
  -e MYSQL_DATABASE=javaee8_lab `
  -e TZ=Asia/Shanghai `
  -p 3307:3306 `
  -v "C:\Users\lenovo\IdeaProjects\JavaEE8Project\sql\init.sql:/docker-entrypoint-initdb.d/01-init.sql:ro" `
  docker.m.daocloud.io/library/mysql:8.0
```

容器**首次**创建时会自动执行 `/docker-entrypoint-initdb.d/` 下的 `.sql`（本项目即 `sql/init.sql`）。已存在的同名数据卷**不会**重复执行初始化脚本——这是最常见的"表是空的"原因，见第 7 章。

### 3.3 启动应用

```powershell
docker run -d --name javaee8-app-unit `
  -p 8080:8080 `
  -e TZ=Asia/Shanghai `
  --link javaee8-mysql-unit:mysql `
  javaee8project:1.0
```

> 手动 `docker run` 必须让应用能解析到 `mysql` 主机名（上面用 `--link`，或自己建 bridge 网络后 `--network`）。用 `docker compose` 时由 compose 自动建网络，无需关心。

**日常推荐用 compose**，`docker run` 仅用于排查：

```powershell
docker compose up -d          # 启动
docker compose ps             # 看状态
docker compose logs -f app    # 跟踪应用日志
docker compose down           # 停止并删除容器（保留数据卷）
```

---

## 4. 数据库初始化（sql/init.sql）

`sql/init.sql` 是一个**可重复执行**的初始化脚本：

- 建库 `javaee8_lab`（`utf8mb4` / `utf8mb4_0900_ai_ci`）；
- `DROP TABLE IF EXISTS` 后重建 `student_score`、`sys_user`；
- 写入 8 名演示学生共 **50 条**成绩记录 + 1 个管理员账号（`admin`，密码以 SHA-256 摘要存储，明文为 `123456`）；
- 开头带 `SET NAMES utf8mb4;`，避免 MySQL 客户端在 `C` locale 下按 latin1 解析中文（不写这一行，容器里会出现 `å¼ ä¸‰` 这种乱码）。

三种使用方式：

**A. 交给容器自动执行（默认）**

`docker-compose.yml` 已挂载：

```yaml
volumes:
  - ./sql/init.sql:/docker-entrypoint-initdb.d/01-init.sql:ro
```

仅在该 MySQL 数据卷第一次创建时执行。

**B. 手动导入到容器内 MySQL**

```powershell
Get-Content .\sql\init.sql -Raw | docker exec -i javaee8-mysql mysql -uroot -p123456 --default-character-set=utf8mb4
```

**C. 导入到本机已装的 MySQL（不用容器）**

```powershell
mysql -uroot -p123456 --default-character-set=utf8mb4 -e "source C:/Users/lenovo/IdeaProjects/JavaEE8Project/sql/init.sql"
```

> Windows 下请用 `-e "source 绝对路径"`，不要用 `mysql < init.sql`：PowerShell 管道会按 GBK 转码，中文会变成 `?` 并触发 `ERROR 1064`。

**重置数据库（清空重来）**：

```powershell
docker compose down
docker volume rm javaee8project_javaee8-mysql-data
docker compose up -d
```

---

## 5. 启动与验证

### 5.1 看状态

```powershell
docker compose ps
```

正常输出：

```
NAME            IMAGE                                            STATUS                    PORTS
javaee8-app     javaee8project:1.0                               Up (healthy)              0.0.0.0:8080->8080/tcp
javaee8-mysql   docker.m.daocloud.io/library/mysql:8.0           Up (healthy)              0.0.0.0:3307->3306/tcp
```

### 5.2 访问

浏览器打开：**http://localhost:8080/JavaEE8Project/login**
用 `admin` / `123456` 登录，应跳转到成绩列表 `/scores`，表格里能看到 50 条成绩。

### 5.3 命令行验证（不打开浏览器）

```powershell
# 登录页应返回 200
(Invoke-WebRequest http://localhost:8080/JavaEE8Project/login -UseBasicParsing).StatusCode

# 未登录直接访问列表，应 302 跳登录
curl.exe -s -o NUL -w "%{http_code}`n" http://localhost:8080/JavaEE8Project/scores

# 数据库里应有 50 条成绩 + 1 个账号
docker exec javaee8-mysql mysql -uroot -p123456 -N -e "select count(*) from javaee8_lab.student_score; select count(*) from javaee8_lab.sys_user;"
```

### 5.4 回归测试（19 项）

项目配套脚本 `regress.py`（放在开发机 `_tmp_lab3` 目录，可复制到任意位置）：

```powershell
python regress.py out.txt
Get-Content out.txt
```

期望末行：

```
RESULT 19/19 PASS
```

覆盖：未登录拦截、登录页、静态资源、错误提示、登录成功跳转、Session 轮换、列表渲染、JSTL 小数格式化、新增、重复录入拦截、注销后会话失效等。

**本次容器化实测结果：19/19 PASS。**

---

## 6. 目录与文件职责

```
JavaEE8Project/
├─ Dockerfile              # 两阶段构建：maven 编译 → tomcat 运行
├─ .dockerignore           # 排除 target/.idea/.git 等，缩小构建上下文
├─ docker-compose.yml      # mysql + app 两个服务，含健康检查、数据卷、端口映射
├─ sql/init.sql            # 建库建表 + 50 条演示成绩 + admin 账号
├─ src/main/java/...        # MVP 分层代码（view/presenter/service/dao/entity/util/web）
├─ src/main/resources/db.properties   # JDBC 配置（构建时被 sed 改写主机）
├─ src/main/webapp/         # JSP + web.xml + 静态资源
└─ pom.xml                 # war 打包，finalName=JavaEE8Project
```

---

## 7. 常见问题（FAQ）

**Q1. `docker compose up` 报 `no configuration file provided: not found`**
当前目录不对。先 `cd` 到 `JavaEE8Project` 根目录（`docker-compose.yml` 所在目录）再执行。

**Q2. 拉镜像失败：`dial tcp: lookup docker.mirrors.ustc.edu.cn: no such host`**
`daemon.json` 里配了失效镜像源，或 Dockerfile 残留 `# syntax=docker/dockerfile:1`。本项目已删除该指令；若仍报错，删掉 `daemon.json` 中失效的 `registry-mirrors` 后重启 Docker Desktop；也可改用其他可用前缀：
`--build-arg REGISTRY=docker.1ms.run/library/`。

**Q3. 页面能开但列表是空的**
初始化脚本没执行。原因通常是**数据卷已存在**（初始化脚本只在首次创建数据卷时跑）。执行第 4 章「重置数据库」。

**Q4. 中文显示成 `å¼ ä¸‰` 这类乱码**
两种可能：
1. 导入 SQL 时未指定字符集——用 `--default-character-set=utf8mb4`，并确保 `init.sql` 顶部有 `SET NAMES utf8mb4;`；
2. 页面本身编码不对——项目已在 `EncodingFilter` 与 JSP `pageEncoding="UTF-8"` 中固定 UTF-8，容器 `LANG=C.UTF-8`、`TZ=Asia/Shanghai` 也已设置。

**Q5. `javaee8-app` 启动后立刻退出**
先看日志：`docker logs javaee8-app`。
- `Communications link failure` → 应用比 MySQL 先起来。compose 已用 `depends_on: service_healthy` 规避；若手动 `docker run`，请等 MySQL 健康后再起应用；
- `UnknownHostException: mysql` → 容器不在同一网络，用 compose 或给应用容器指定包含 MySQL 的网络。

**Q6. 8080 / 3307 端口被占用**
`netstat -ano | findstr :8080` 找到 PID 后结束进程，或改 `docker-compose.yml` 的宿主端口（如 `"8081:8080"`、`"3308:3306"`）再 `docker compose up -d`。

**Q7. 想连本机已装的 MySQL，不用容器**
构建时把 `DB_HOST` 换成本机地址：

```powershell
docker build -t javaee8project:local --build-arg DB_HOST=host.docker.internal .
```

Windows 下 `host.docker.internal` 由 Docker Desktop 提供；Docker Desktop 中需开启 "Expose daemon on tcp" 才能被容器访问的场景，请改用 `--add-host`。

**Q8. 代码改了怎么重新生效**

```powershell
docker compose up -d --build app
```

只有 `app` 会重建，MySQL 容器和数据卷保持不变。

**Q9. 想看 SQL 到底初始化成功没有**

```powershell
docker exec -it javaee8-mysql mysql -uroot -p123456 javaee8_lab -e "show tables; select count(*) from student_score;"
```

**Q10. 怎么彻底停掉并清理**
```powershell
docker compose down              # 停容器、删容器和网络，保留数据卷
docker compose down -v           # 连数据卷一起删（数据会丢）
docker rmi javaee8project:1.0    # 删应用镜像
```
---
