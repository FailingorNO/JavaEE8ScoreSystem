<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%--
    登录页（JSTL / EL 改造点之一：条件判断）
    ------------------------------------------------------------
    改造前：<% if (msg != null && msg.equals("needLogin")) { %> … <% } %> 一堆脚本片段；
    改造后：<c:if test="${param.msg eq 'needLogin'}">，页面里没有一行 Java 代码。
    提示语全部走 EL 直接从 request / param 取值，Servlet 只负责转发。
--%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>登录 - 学生成绩查询</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/style.css">
</head>
<body>
<div class="wrap narrow">
    <header class="top">
        <h1>登录</h1>
        <p>JavaEE 8 · HttpSession + Filter 登录检查示例</p>
    </header>

    <%-- 未登录被拦下来时的提示 --%>
    <c:if test="${param.msg eq 'needLogin'}">
        <div class="banner err">请先登录，登录后会自动回到你刚才要访问的页面。</div>
    </c:if>

    <%-- 点击注销后的提示 --%>
    <c:if test="${param.msg eq 'logout'}">
        <div class="banner ok">已退出登录，会话已销毁（session.invalidate）。</div>
    </c:if>

    <%-- 用户名或密码错误：由 LoginServlet 转发回来时放进 request 属性 --%>
    <c:if test="${not empty requestScope.error}">
        <div class="banner err"><c:out value="${requestScope.error}"/></div>
    </c:if>

    <div class="card form-card">
        <form method="post" action="${pageContext.request.contextPath}/login">
            <%-- 带上原始访问地址，登录成功后跳回去（AuthFilter 拼进 url 的 target 参数） --%>
            <input type="hidden" name="target" value="<c:out value='${param.target}'/>">

            <div class="field">
                <label for="username">用户名 <b>*</b></label>
                <input type="text" id="username" name="username" maxlength="20"
                       value="<c:out value='${requestScope.username}'/>" placeholder="如 admin" required autofocus>
            </div>
            <div class="field">
                <label for="password">密码 <b>*</b></label>
                <input type="password" id="password" name="password" maxlength="40"
                       placeholder="如 123456" required>
                <p class="hint">演示账号：admin / 123456（库里存的是 SHA-256 摘要，不是明文）。</p>
            </div>

            <div class="actions">
                <button class="btn" type="submit">登录</button>
            </div>
        </form>
    </div>

    <footer class="foot">
        提交 → LoginServlet#doPost → UserService#login（校验密码）→ Session 写入 loginUser → 重定向
    </footer>
</div>
</body>
</html>
