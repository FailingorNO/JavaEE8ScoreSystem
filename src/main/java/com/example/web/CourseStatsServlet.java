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
 * 课程统计入口：GET /courses/stats
 *
 * <p>分组与排序在 CourseService，投影到页面在 {@link com.example.presenter.CourseStatsPresenter}。</p>
 */
@WebServlet(name = "courseStatsServlet", urlPatterns = "/courses/stats")
public class CourseStatsServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        PresenterFactory.courseStats(new ServletView(request, response)).onLoad();
    }
}
