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
 * 新增成绩入口：GET /scores/add 显示表单，POST /scores/add 提交保存。
 *
 * <p>PRG（成功后重定向、失败后回填转发）的分支判断在
 * {@link com.example.presenter.ScoreAddPresenter}，这里只做请求分发。</p>
 */
@WebServlet(name = "scoreAddServlet", urlPatterns = "/scores/add")
public class ScoreAddServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        PresenterFactory.scoreAdd(new ServletView(request, response)).onGet();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        PresenterFactory.scoreAdd(new ServletView(request, response)).onPost();
    }
}
