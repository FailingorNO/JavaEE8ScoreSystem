package com.example.view;

import com.example.entity.CourseStat;

import java.io.IOException;
import java.util.List;

/** 课程统计页视图契约：分组、平均分、最高分、最低分全部由 Service 算好，页面只负责排版。 */
public interface CourseStatsView extends View {

    void renderStats(List<CourseStat> stats) throws IOException;
}
