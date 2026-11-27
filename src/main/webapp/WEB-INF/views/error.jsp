<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%--
    统一错误页：web.xml 里针对 AppException / Throwable / 404 / 500 配置。
    ------------------------------------------------------------
    为什么要有它？
      重构前每个 Servlet 自己 try-catch 拼一段错误 HTML，样式还不统一；
      现在异常一路抛到容器，容器按 <error-page> 找到这里，页面只读三个标准属性：
        javax.servlet.error.status_code / error.message / error.exception
--%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>出错了 - 学生成绩查询</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/style.css">
</head>
<body>
<div class="wrap narrow">
    <header class="top">
        <h1>页面出错了</h1>
        <p>统一错误页（web.xml &lt;error-page&gt;）</p>
    </header>

    <div class="card form-card">
        <div class="banner err">
            <c:choose>
                <c:when test="${not empty requestScope['javax.servlet.error.message']}">
                    <c:out value="${requestScope['javax.servlet.error.message']}"/>
                </c:when>
                <c:otherwise>操作未能完成，请稍后重试。</c:otherwise>
            </c:choose>
        </div>

        <p class="hint">
            状态码：
            <c:out value="${requestScope['javax.servlet.error.status_code']}"/>
            <%-- 注意：EL 不允许访问 .class，异常信息统一取 getMessage() --%>
            <c:if test="${not empty requestScope['javax.servlet.error.exception']}">
                ｜异常信息：
                <c:out value="${requestScope['javax.servlet.error.exception'].message}"
                       default="（无详细信息，请查看 Tomcat 控制台）"/>
            </c:if>
        </p>

        <div class="actions">
            <a class="btn" href="${pageContext.request.contextPath}/scores">返回成绩列表</a>
            <a class="btn grey" href="${pageContext.request.contextPath}/login">去登录</a>
        </div>
    </div>

    <footer class="foot">
        排查顺序：看 Tomcat 控制台异常栈 → 确认 MySQL 是否启动、db.properties 是否正确 → 再回头查业务校验
    </footer>
</div>
</body>
</html>
