package com.example.web;

import com.example.presenter.PresenterFactory;
import com.example.view.ServletView;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 注销入口：GET /logout（页面上是普通链接，不需要表单）。
 *
 * <p>销毁会话的动作在 {@link com.example.presenter.LogoutPresenter}，
 * 这里只负责把 POST 也一并接住（有人用表单提交时不会 405）。</p>
 */
@WebServlet(name = "logoutServlet", urlPatterns = "/logout")
public class LogoutServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        PresenterFactory.logout(new ServletView(request, response)).onLogout();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}
