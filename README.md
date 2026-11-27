# JavaEE8Project — 学生成绩管理系统（MVP 架构版）

JavaEE 8 课程实验项目：会话登录、过滤器鉴权、JSTL 视图、DAO/Service 分层、统一错误页，
本版本在原 MVC 结构上**改造为标准 MVP 架构**，业务功能、数据库结构和页面表现保持不变。

## 一、技术基线

| 项目 | 版本 / 说明 |
| --- | --- |
| JDK | 11.0.33（`javax.*`，不得使用 `jakarta.*`） |
| Servlet API | `javax.servlet-api:4.0.1`（provided） |
| JSTL | `javax.servlet:jstl:1.2`（compile，打进 WAR） |
| 容器 | Apache Tomcat 9.0.124（**禁止 Tomcat 10+**） |
| 构建 | Maven 3.8.8，`war` 打包，context path `/JavaEE8Project` |
| 数据库 | MySQL 8.0.13 / 库名 `javaee8_lab` / 驱动 `mysql-connector-j:8.0.33` |
| 视图 | JSP + JSTL + EL，CSS 见 `src/main/webapp/static/style.css` |

数据库连接配置位于 `src/main/resources/db.properties`。

## 二、MVP 分层与职责

MVP（Model–View–Presenter）与 MVC 的关键差别：**View 是被动视图**，只负责「把数据渲染出来」和
「把用户输入交出去」，不做业务判断；**Presenter 承担原来 Servlet 里的全部流程控制与业务编排**；
Servlet 退化为极薄的入口适配器，不再出现 `request.setAttribute` + `forward` 这类散落的控制代码。

```
浏览器请求
   │
   ▼
Filter 链（EncodingFilter → AuthFilter）        ← 未改动
   │
   ▼
Servlet（web 层，薄入口，仅 4~6 行）
   │  new ServletView(req, resp)
   ▼
Presenter（presenter 层，全部控制逻辑）
   │  ├─ 读参数 / 校验 / 组装
   │  ├─ 调用 Service（service 层，事务与业务规则）
   │  └─ 通过 View 接口下发渲染指令或重定向
   ▼
ServletView（view 层的 Servlet API 适配器）
   │  setAttribute / getSession / forward / sendRedirect
   ▼
JSP（WEB-INF/views/*.jsp，只读 EL 数据，不做业务判断）
```

### 包结构与职责

| 层 | 包 | 内容 | 职责 |
| --- | --- | --- | --- |
| View 契约 | `com.example.view` | `View`、`LoginView`、`ScoreListView`、`ScoreAddView`、`CourseStatsView` | 只声明「这一屏能做什么」，不引用 `HttpServletRequest` |
| View 实现 | `com.example.view` | `ServletView` | 唯一接触 Servlet API 的视图类，把接口调用翻译成 `setAttribute`/`forward`/`sendRedirect` |
| Presenter | `com.example.presenter` | `LoginPresenter`、`LogoutPresenter`、`ScoreListPresenter`、`ScoreAddPresenter`、`CourseStatsPresenter`、`PresenterFactory` | 控制流程、参数校验、会话操作、异常转提示，只依赖 View 接口与 Service |
| Web 入口 | `com.example.web` | `LoginServlet`、`LogoutServlet`、`ScoreListServlet`、`ScoreAddServlet`、`CourseStatsServlet` | 只做「造 View → 取 Presenter → 调 `onGet/onPost/onLoad`」 |
| 业务 | `com.example.service` | `UserService`、`ScoreService`、`CourseService`、`ServiceException` | 业务规则、重复校验、密码摘要、统计聚合 |
| 数据 | `com.example.dao` | `BaseDao`、`RowMapper`、`StudentScoreDao`、`SysUserDao`、`CourseDao`、`CourseStat` | JDBC 模板、结果集映射 |
| 实体/工具 | `com.example.entity`、`com.example.util` | `StudentScore`、`SysUser`、`SessionKeys`、`PasswordUtil`、`DBUtil` | POJO、会话键常量、SHA-256、连接获取 |
| 过滤/配置 | `com.example.web`、`web.xml` | `EncodingFilter`、`AuthFilter`、错误页映射 | 编码、登录拦截、统一异常页 |

### MVC → MVP 对照

| 改造前（MVC） | 改造后（MVP） |
| --- | --- |
| `LoginServlet.doPost` 里直接取参数、调 Service、`session.setAttribute`、`sendRedirect` | `LoginServlet` 一行转发给 `LoginPresenter.onPost()`；会话与跳转由 Presenter 编排 |
| Servlet 内 `request.setAttribute("scores", list)` + `forward` | Presenter 调 `ScoreListView.renderList(...)`，由 `ServletView` 落到具体 JSP 与属性名 |
| 表单回填、错误提示散落在多个 Servlet | 语义化接口方法：`renderForm(studentNo, studentName, courseName, score, error)` |
| 统计页 Servlet 自己算/取数据再转发 | `CourseStatsPresenter.onLoad()` → `CourseStatsView.renderStats(list)` |
| 每个 Servlet 里 `new XxxService()` | `PresenterFactory` 集中创建，Servlet 不感知 Service |
| 页面细节（JSP 路径、属性名）与流程控制混在 Servlet | 全部收敛到 `ServletView` 常量与实现，Presenter 不知道 JSP 在哪 |

### 关键类说明

- `View`：`param / set / sessionAttr / setSessionAttr / changeSessionId / setSessionTimeout /
  invalidateSession / contextPath / forward / redirect / isPost`。
- `ServletView`：实现上述全部接口；`changeSessionId()` 先确保会话存在再调用
  `request.changeSessionId()`（防会话固定攻击）；`forward` 把 `ServletException` 统一包成
  `AppException("页面渲染失败：...")`，交给 `web.xml` 的错误页兜底。
- `LoginPresenter`：登录成功后 `changeSessionId()` → 写 `SessionKeys.LOGIN_USER` 与登录时间 →
  `setSessionTimeout(1800)` → 跳回 `target`；`target` 仅接受以 `/` 开头且不以 `//` 开头的站内路径，
  否则回默认列表页（防开放重定向）。
- `LogoutPresenter`：`invalidateSession()` 后重定向到登录页并带提示。
- `PresenterFactory`：`login / logout / scoreList / scoreAdd / courseStats` 五个静态工厂方法。

## 三、功能与路由

| 路径 | 方法 | 说明 | 需登录 |
| --- | --- | --- | --- |
| `/login` | GET / POST | 登录页展示 / 提交登录 | 否 |
| `/logout` | GET / POST | 注销并清空会话 | 是 |
| `/scores` | GET | 成绩列表（支持 `keyword` 模糊查询、`msg` 提示） | 是 |
| `/scores/add` | GET / POST | 新增成绩表单 / 提交新增（学号+课程唯一，重复被拒） | 是 |
| `/courses/stats` | GET | 课程成绩统计（平均分、最高分、人数） | 是 |
| 其他 | * | 404 与异常统一走 `/WEB-INF/views/error.jsp` | — |

演示账号：`admin / 123456`（`sys_user` 表存 SHA-256 摘要，不存明文）。

## 四、构建与部署

```bash
# 1. 构建
mvn clean package

# 2. 部署（先停 Tomcat，清掉旧的解压目录，再放新 war）
#    删除 webapps\JavaEE8Project 目录与旧 war，然后复制：
#    target\JavaEE8Project.war  ->  %CATALINA_HOME%\webapps\

# 3. 启动
%CATALINA_HOME%\bin\startup.bat

# 4. 访问
#    http://localhost:8080/JavaEE8Project/login
```

环境变量需指向 JDK 11 与 Tomcat 9：

```powershell
$env:JAVA_HOME='C:\Users\lenovo\tools\jdk-11.0.33'
$env:CATALINA_HOME='C:\Users\lenovo\tools\apache-tomcat-9.0.124'
```

> 注意：用 `catalina.bat run` 在前台/后台跑会随进程结束而停止，日常开发建议直接双击 `startup.bat`。

## 五、验证方式

`C:\Users\lenovo\Coze\Drive\编程专家\_tmp_lab3\regress.py`（会话/过滤器/分层实验回归脚本）覆盖 19 项断言，含：

- 未登录访问受保护资源 → 302 且带 `needLogin`、`target` 参数；
- 放行名单（登录页、静态资源）可匿名访问；
- 错误密码 → 停留登录页并提示；
- 登录成功 → 302，且 `JSESSIONID` 发生变化（会话固定防护）；
- 列表页 200、显示当前登录用户、金额两位小数、无 `<%` 原生脚本、fail 类提示；
- 新增成功 302、中文不乱码、重复学号+课程被拒；
- 注销 302，注销后访问列表重新被拦截。

执行：

```bash
python regress.py result.txt
# 期望输出：RESULT 19/19 PASS
```

MVP 改造后已完整复跑：19/19 通过；另手工验证 `/courses/stats` 正常渲染、
登录带 `target=/courses/stats` 正确回跳、不存在路径返回自定义 404 页。

## 六、改造边界说明

- **未改动**：`web.xml`、`AuthFilter`/`EncodingFilter`、全部 JSP 与 CSS、`entity`、`dao`（含 `BaseDao`/`RowMapper`）、
  `service`、`util`、数据库表结构与数据、`db.properties`。
- **重写**：5 个 Servlet 收敛为入口；新增 `view` 与 `presenter` 两个包（共 12 个类）。
- 页面 URL、参数名、跳转语义、提示文案与改造前一致，前端无需任何调整。
