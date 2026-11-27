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
 * 登录入口（MVP 中的「视图适配器启动点」，不再是控制器）。
 *
 * <p>MVC 版本里这个类要做「判已登录 → 调 Service → 写 Session → 选跳转」，一共四件事；
 * MVP 版本里它只做一件事：<b>造一个 View，把请求交给 Presenter</b>。
 * 业务编排全在 {@link com.example.presenter.LoginPresenter}，页面细节全在
 * {@link com.example.view.ServletView}。</p>
 */
@WebServlet(name = "loginServlet", urlPatterns = "/login")
public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        PresenterFactory.login(new ServletView(request, response)).onGet();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        PresenterFactory.login(new ServletView(request, response)).onPost();
    }
}
