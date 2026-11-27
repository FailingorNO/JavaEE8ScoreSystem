<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%--
    课程统计页：展示成绩列表中出现的不重复课程名；
    每门课内部按成绩从高到低列出学生成绩。
    数据由 CourseStatsServlet 写入 request.courseStats。
--%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>课程统计</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/style.css">
    <style>
        .course-block { padding: 18px 22px; border-bottom: 1px solid var(--line); }
        .course-block:last-child { border-bottom: 0; }
        .course-block h3 { margin: 0 0 4px; font-size: 16px; }
        .course-block .meta { margin: 0 0 10px; color: var(--ink-soft); font-size: 12.5px; }
    </style>
</head>
<body>
<div class="wrap">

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
        <h1>课程统计</h1>
        <p>从成绩列表中提取不重复课程｜共 ${fn:length(courseStats)} 门课程</p>
    </header>

    <div class="toolbar">
        <a class="btn grey" href="${pageContext.request.contextPath}/scores">返回成绩列表</a>
    </div>

    <div class="card">
        <c:choose>
            <c:when test="${empty courseStats}">
                <div class="empty">当前成绩列表中没有课程数据，请先录入成绩。</div>
            </c:when>
            <c:otherwise>
                <c:forEach items="${courseStats}" var="stat">
                    <section class="course-block">
                        <h3>
                            <c:out value="${stat.courseName}"/>
                            <span class="muted">共 ${fn:length(stat.scores)} 条成绩</span>
                        </h3>
                        <p class="meta">
                            平均分 <fmt:formatNumber value="${stat.averageScore}" pattern="0.00"/>
                            ｜最高分 <fmt:formatNumber value="${stat.maxScore}" pattern="0.00"/>
                            ｜最低分 <fmt:formatNumber value="${stat.minScore}" pattern="0.00"/>
                        </p>
                        <table>
                            <thead>
                            <tr>
                                <th>排名</th>
                                <th>学号</th>
                                <th>姓名</th>
                                <th>成绩</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach items="${stat.scores}" var="item" varStatus="loop">
                                <tr>
                                    <td class="num">${loop.index + 1}</td>
                                    <td class="num"><c:out value="${item.studentNo}"/></td>
                                    <td><c:out value="${item.studentName}"/></td>
                                    <td class="num score ${item.failed ? 'fail' : ''}">
                                        <fmt:formatNumber value="${item.score}" pattern="0.00"/>
                                    </td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </section>
                </c:forEach>
            </c:otherwise>
        </c:choose>
    </div>

    <footer class="foot">
        /courses/stats → CourseStatsServlet → CourseService → CourseDao → MySQL → course-stats.jsp（JSTL/EL 渲染）
    </footer>
</div>
</body>
</html>
