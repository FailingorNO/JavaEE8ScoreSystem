package com.example.view;

import com.example.entity.CourseStat;
import com.example.entity.StudentScore;
import com.example.exception.AppException;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

/**
 * 视图适配器：把 MVP 的 View 接口翻译成 Servlet API。
 *
 * <p>整个项目里，只有这个类直接接触 request / response 的读写；
 * Presenter 只面向接口编程，Servlet 只负责「造一个 View、把请求交给 Presenter」。
 * 这正是 MVP 与 MVC 的关键差别：MVC 里控制器直接操作 request 转发，
 * 业务编排和视图细节混在一起；MVP 里两者被 View 接口隔开。</p>
 *
 * <p>四个页面接口由一个适配器统一实现，是因为它们的底层动作完全相同（设属性 + 转发），
 * 差別只在「属性名和 JSP 路径」；如果要换视图技术（比如换成 Thymeleaf 或 JSON 接口），
 * 只需要再写一个实现类，Presenter 一行都不用改。</p>
 */
public class ServletView implements LoginView, ScoreListView, ScoreAddView, CourseStatsView {

    private static final String LOGIN_JSP = "/WEB-INF/views/login.jsp";
    private static final String SCORE_LIST_JSP = "/WEB-INF/views/score-list.jsp";
    private static final String SCORE_ADD_JSP = "/WEB-INF/views/score-add.jsp";
    private static final String COURSE_STATS_JSP = "/WEB-INF/views/course-stats.jsp";

    private final HttpServletRequest request;
    private final HttpServletResponse response;

    public ServletView(HttpServletRequest request, HttpServletResponse response) {
        this.request = request;
        this.response = response;
    }

    // ---------------- 通用能力 ----------------

    @Override
    public String param(String name) {
        return request.getParameter(name);
    }

    @Override
    public void set(String key, Object value) {
        request.setAttribute(key, value);
    }

    @Override
    public Object sessionAttr(String key) {
        HttpSession session = request.getSession(false);
        return session == null ? null : session.getAttribute(key);
    }

    @Override
    public void setSessionAttr(String key, Object value) {
        request.getSession(true).setAttribute(key, value);
    }

    @Override
    public void changeSessionId() {
        // changeSessionId() 要求当前请求已经绑定会话，否则抛 IllegalStateException
        request.getSession(true);
        request.changeSessionId();
    }

    @Override
    public void setSessionTimeout(int seconds) {
        request.getSession(true).setMaxInactiveInterval(seconds);
    }

    @Override
    public void invalidateSession() {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }

    @Override
    public String contextPath() {
        return request.getContextPath();
    }

    @Override
    public void forward(String jsp) throws IOException {
        RequestDispatcher dispatcher = request.getRequestDispatcher(jsp);
        try {
            dispatcher.forward(request, response);
        } catch (ServletException e) {
            // 转发阶段的容器异常（JSP 编译错误等）统一交给 web.xml 的错误页
            throw new AppException("页面渲染失败：" + jsp, e);
        }
    }

    @Override
    public void redirect(String path) throws IOException {
        // Presenter 只写应用内路径（/scores、/login?msg=...），上下文路径在这里补
        response.sendRedirect(request.getContextPath() + path);
    }

    @Override
    public boolean isPost() {
        return "POST".equalsIgnoreCase(request.getMethod());
    }

    // ---------------- 各页面的语义操作 ----------------

    @Override
    public void renderForm(String username, String error) throws IOException {
        set("username", username);
        set("error", error);
        forward(LOGIN_JSP);
    }

    @Override
    public void renderList(List<StudentScore> scores, String keyword, String message, String error)
            throws IOException {
        set("scores", scores);
        set("keyword", keyword);
        set("message", message);
        set("error", error);
        forward(SCORE_LIST_JSP);
    }

    @Override
    public void renderForm(String studentNo, String studentName, String courseName, String score,
                           String error) throws IOException {
        set("studentNo", studentNo);
        set("studentName", studentName);
        set("courseName", courseName);
        set("score", score);
        set("error", error);
        forward(SCORE_ADD_JSP);
    }

    @Override
    public void renderStats(List<CourseStat> stats) throws IOException {
        set("courseStats", stats);
        forward(COURSE_STATS_JSP);
    }
}
