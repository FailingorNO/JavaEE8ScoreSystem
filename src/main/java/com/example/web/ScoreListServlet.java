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
 * 成绩列表入口：GET /scores[?keyword=xxx]
 *
 * <p>登录检查仍由 AuthFilter 完成，所以进到这里的请求一定是已登录的。
 * 查询、降级、转发都在 {@link com.example.presenter.ScoreListPresenter} 里。</p>
 */
@WebServlet(name = "scoreListServlet", urlPatterns = "/scores")
public class ScoreListServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        PresenterFactory.scoreList(new ServletView(request, response)).onLoad();
    }
}
