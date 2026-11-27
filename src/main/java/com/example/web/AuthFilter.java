package com.example.web;

import com.example.entity.SysUser;
import com.example.util.SessionKeys;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

/**
 * 过滤器 2：登录检查（链上的第二个，排在编码过滤器之后）。
 *
 * 拦截路径：映射到 /*，由放行名单决定谁可以“不登录就通过”：
 *   /login、/logout、/static/*、/favicon.ico、/index.jsp、/
 * 其余请求（/scores、/scores/add …）一律要求 Session 中存在 loginUser，
 * 否则 302 到 /login?msg=needLogin&target=原地址，登录成功后自动跳回原页面。
 *
 * 三个容易踩的点，代码里都处理了：
 *   1. 用 getSession(false)：不发新 Session，只查已有的；
 *   2. 放行名单在 init() 里从 web.xml 读，不硬编码在 if 里；
 *   3. 跳转地址做 URL 编码，避免 target 里带 ? 和 & 时被截断。
 */
public class AuthFilter implements Filter {

    /** 放行名单，支持末尾 * 前缀匹配，如 /static/* */
    private final List<String> excludes = new ArrayList<>();

    private String loginPage = "/login";

    @Override
    public void init(FilterConfig filterConfig) {
        String excludeParam = filterConfig.getInitParameter("exclude");
        if (excludeParam != null) {
            for (String item : excludeParam.split(",")) {
                String path = item.trim();
                if (!path.isEmpty()) {
                    excludes.add(path);
                }
            }
        }
        String configuredLogin = filterConfig.getInitParameter("loginPage");
        if (configuredLogin != null && !configuredLogin.trim().isEmpty()) {
            this.loginPage = configuredLogin.trim();
        }
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        // 去掉上下文路径，得到应用内路径，如 /scores
        String path = req.getRequestURI().substring(req.getContextPath().length());

        if (isExcluded(path)) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession(false);
        SysUser loginUser = session == null
                ? null
                : (SysUser) session.getAttribute(SessionKeys.LOGIN_USER);

        if (loginUser != null) {
            // 已登录：放行，后面的 Servlet / JSP 直接从 Session 取用户
            chain.doFilter(request, response);
            return;
        }

        // 未登录：记住想去哪，登录成功后跳回来
        String target = path;
        String query = req.getQueryString();
        if (query != null && !query.isEmpty()) {
            target = target + "?" + query;
        }

        String redirect = req.getContextPath() + loginPage + "?msg=needLogin&target=" + encode(target);
        resp.sendRedirect(redirect);
    }

    /** 放行判断：精确匹配，或 /static/* 这类前缀匹配。 */
    private boolean isExcluded(String path) {
        for (String pattern : excludes) {
            if (pattern.endsWith("/*")) {
                if (path.startsWith(pattern.substring(0, pattern.length() - 1))) {
                    return true;
                }
            } else if (pattern.equals(path)) {
                return true;
            }
        }
        return false;
    }

    private String encode(String value) {
        try {
            return URLEncoder.encode(value, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            return "";
        }
    }

    @Override
    public void destroy() {
        excludes.clear();
    }
}
