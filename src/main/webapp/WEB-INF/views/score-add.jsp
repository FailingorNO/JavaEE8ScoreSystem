<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%--
    新增成绩页（JSTL / EL 改造）
    改造前：页面顶部 scriptlet 取 5 个属性并逐个判 null，表单里 <%= Html.escape(...) %>；
    改造后：${requestScope.xxx} 直接回填，c:out 自动转义，空值天然输出空串。
--%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>新增成绩 - 学生成绩查询</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/style.css">
</head>
<body>
<div class="wrap">

    <div class="userbar">
        <span>
            当前用户：<b><c:out value="${sessionScope.loginUser.displayName}"/></b>
            <span class="muted">登录时间 ${sessionScope.loginTime}</span>
        </span>
        <a class="btn grey" href="${pageContext.request.contextPath}/logout">注销</a>
    </div>

    <header class="top">
        <h1>新增成绩</h1>
        <p>表单字段与表结构一一对应；提交后由 Service 做业务校验，通过才写入 MySQL</p>
    </header>

    <%-- 校验失败时由 ScoreAddServlet 把 error 放进 request --%>
    <c:if test="${not empty requestScope.error}">
        <div class="banner err"><c:out value="${requestScope.error}"/></div>
    </c:if>

    <div class="card form-card">
        <form method="post" action="${pageContext.request.contextPath}/scores/add">
            <div class="field">
                <label for="studentNo">学号 <b>*</b></label>
                <input type="text" id="studentNo" name="studentNo" maxlength="20"
                       value="<c:out value='${requestScope.studentNo}'/>"
                       placeholder="4~20 位数字或字母，如 24110111000" required>
            </div>
            <div class="field">
                <label for="studentName">姓名 <b>*</b></label>
                <input type="text" id="studentName" name="studentName" maxlength="20"
                       value="<c:out value='${requestScope.studentName}'/>" placeholder="如 小明" required>
            </div>
            <div class="field">
                <label for="courseName">课程名称 <b>*</b></label>
                <input type="text" id="courseName" name="courseName" maxlength="40"
                       value="<c:out value='${requestScope.courseName}'/>"
                       placeholder="如 Java EE及高级开发" required>
            </div>
            <div class="field">
                <label for="score">成绩 <b>*</b></label>
                <input type="text" id="score" name="score" maxlength="6"
                       value="<c:out value='${requestScope.score}'/>"
                       placeholder="0 ~ 100，可带两位小数，如 88.5" required>
                <p class="hint">服务端校验：不能为空、必须是数字、范围 0~100、同一学号同一课程不可重复录入。</p>
            </div>

            <div class="actions">
                <button class="btn" type="submit">保存</button>
                <a class="btn grey" href="${pageContext.request.contextPath}/scores">返回列表</a>
            </div>
        </form>
    </div>

    <footer class="foot">
        提交 → ScoreAddServlet#doPost → ScoreService#create（校验）→ StudentScoreDao#insert（BaseDao 执行）→ 重定向回 /scores
    </footer>
</div>
</body>
</html>
