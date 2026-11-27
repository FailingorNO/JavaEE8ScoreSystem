<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    // 入口页：直接跳到成绩列表；未登录时会被 AuthFilter 拦到登录页
    response.sendRedirect(request.getContextPath() + "/scores");
%>
