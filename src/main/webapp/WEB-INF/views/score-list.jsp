<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%--
    成绩列表页（JSTL / EL 改造后，页面不再需要 import 实体类与 Html 工具类）
    ------------------------------------------------------------
    改造前：页面顶部 5 行 page import + 一段 scriptlet 取属性，
            表格里 for 循环 + if 判断 + Html.escape 手动转义。
    改造后：0 行 Java 代码。
      ① 列表展示   <c:forEach items="${scores}" var="item">
      ② 条件判断   <c:if>（提示条 / 空列表）、<c:choose>（及格与不及格样式）
      ③ 循环输出   c:out 自动转义 + fmt:formatNumber 统一两位小数
--%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>学生成绩查询</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/style.css">
</head>
<body>
<div class="wrap">

    <%-- 顶栏：当前登录用户来自 Session，注销是一次 GET 请求 --%>
    <div class="userbar">
        <span>
            当前用户：<b><c:out value="${sessionScope.loginUser.displayName}"/></b>
            <c:if test="${not empty sessionScope.loginUser.role}">
                <span class="tag"><c:out value="${sessionScope.loginUser.role}"/></span>
            </c:if>
            <span class="muted">登录时间 ${sessionScope.loginTime}</span>
        </span>
        <a class="btn grey" href="${pageContext.request.contextPath}/logout">注销</a>
    </div>

    <header class="top">
        <h1>学生成绩查询</h1>
        <p>JavaEE 8 · Servlet + Filter + JSP(JSTL/EL) + JDBC 分层示例｜共 ${fn:length(scores)} 条记录</p>
    </header>

    <%-- ① 条件判断：成功提示（PRG 重定向带回的 msg） --%>
    <c:if test="${not empty message}">
        <div class="banner ok">
            <c:choose>
                <c:when test="${message eq 'loginOk'}">登录成功，欢迎回来。</c:when>
                <c:otherwise><c:out value="${message}"/></c:otherwise>
            </c:choose>
        </div>
    </c:if>

    <%-- ① 条件判断：查询失败提示 --%>
    <c:if test="${not empty requestScope.error}">
        <div class="banner err"><c:out value="${requestScope.error}"/></div>
    </c:if>

    <div class="toolbar">
        <form method="get" action="${pageContext.request.contextPath}/scores">
            <input type="text" name="keyword" value="<c:out value='${keyword}'/>"
                   placeholder="按学号 / 姓名 / 课程筛选，留空查全部">
            <button class="btn ghost" type="submit">查询</button>
            <a class="btn grey" href="${pageContext.request.contextPath}/scores">重置</a>
        </form>
        <a class="btn ghost" href="${pageContext.request.contextPath}/courses/stats">课程统计</a>
        <a class="btn" href="${pageContext.request.contextPath}/scores/add">新增成绩</a>
    </div>

    <div class="card">
        <%-- 空列表：c:if + c:otherwise 组合，替代原来的 if (scores.isEmpty()) --%>
        <c:choose>
            <c:when test="${empty scores}">
                <div class="empty">暂无成绩记录，点击右上角「新增成绩」录入第一条。</div>
            </c:when>
            <c:otherwise>
                <table>
                    <thead>
                    <tr>
                        <th>ID</th>
                        <th>学号</th>
                        <th>姓名</th>
                        <th>课程</th>
                        <th>成绩</th>
                        <th>创建时间</th>
                    </tr>
                    </thead>
                    <tbody>
                    <%-- ② 循环输出：一行 for 循环替代 20 行 scriptlet --%>
                    <c:forEach items="${scores}" var="item">
                        <tr>
                            <td class="num"><c:out value="${item.id}"/></td>
                            <td class="num"><c:out value="${item.studentNo}"/></td>
                            <td><c:out value="${item.studentName}"/></td>
                            <td><c:out value="${item.courseName}"/></td>
                            <%-- ③ 条件判断：及格 / 不及格样式由实体 isFailed() 提供，页面不写比较逻辑 --%>
                            <td class="num score ${item.failed ? 'fail' : ''}">
                                <fmt:formatNumber value="${item.score}" pattern="0.00"/>
                            </td>
                            <td class="time"><c:out value="${item.createdAtText}"/></td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </c:otherwise>
        </c:choose>
    </div>

    <footer class="foot">
        浏览器 → AuthFilter（登录检查）→ ScoreListServlet → ScoreService → StudentScoreDao → MySQL → score-list.jsp（JSTL/EL 渲染）
    </footer>
</div>
</body>
</html>
