package com.example.presenter;

import com.example.service.CourseService;
import com.example.view.CourseStatsView;

import java.io.IOException;

/**
 * 课程统计页 Presenter。
 *
 * <p>分组、平均分、最高分、最低分全部在 CourseService 里算完；Presenter 只做
 * 「取数据 → 交给视图」，因此页面里一条 Java 表达式都没有，全是 EL + JSTL。</p>
 */
public class CourseStatsPresenter {

    private final CourseStatsView view;
    private final CourseService courseService;

    public CourseStatsPresenter(CourseStatsView view, CourseService courseService) {
        this.view = view;
        this.courseService = courseService;
    }

    /** GET /courses/stats */
    public void onLoad() throws IOException {
        view.renderStats(courseService.listCourseStats());
    }
}
