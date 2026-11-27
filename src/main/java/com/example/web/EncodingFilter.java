package com.example.web;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import java.io.IOException;

/**
 * 过滤器 1：统一 UTF-8 编码（链上的第一个）。
 *
 * 为什么要放在最前面？
 *   doFilter 后半段是“逆序回栈”执行的，编码必须在任何 Filter / Servlet 读取参数
 *   之前就设好 —— 一旦有代码先调了 request.getParameter()，参数编码就被固化了，
 *   之后再 setCharacterEncoding 已经无效。所以编码过滤器永远排第一。
 *
 * 注册方式：本类不再用 @WebFilter 注解，改由 WEB-INF/web.xml 声明，
 * 目的就是让“先编码、后鉴权”的顺序由 <filter-mapping> 的书写顺序决定，
 * 而不是由容器扫描注解的顺序决定。
 */
public class EncodingFilter implements Filter {

    private String encoding = "UTF-8";

    @Override
    public void init(FilterConfig filterConfig) {
        String configured = filterConfig.getInitParameter("encoding");
        if (configured != null && !configured.trim().isEmpty()) {
            this.encoding = configured.trim();
        }
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        // 请求体编码（对 POST 表单生效）
        request.setCharacterEncoding(encoding);
        // 响应编码与默认内容类型（JSP 里也声明了 pageEncoding，这里作为兜底）
        response.setCharacterEncoding(encoding);
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        // 无需释放资源
    }
}
