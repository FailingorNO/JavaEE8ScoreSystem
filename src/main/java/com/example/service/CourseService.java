package com.example.service;

import com.example.dao.CourseDao;
import com.example.entity.CourseStat;
import com.example.entity.StudentScore;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 课程统计业务层：把成绩记录按课程名分组，得到不重复的课程列表。
 * 每组内部按分数从高到低排列，并计算平均分、最高分、最低分。
 */
public class CourseService {

    private static final Comparator<StudentScore> SCORE_DESC = Comparator.comparing(
            StudentScore::getScore,
            Comparator.nullsLast(Comparator.<BigDecimal>reverseOrder()));

    private final CourseDao courseDao = new CourseDao();

    public List<CourseStat> listCourseStats() {
        List<StudentScore> rows = courseDao.findAllScoresForStats();

        Map<String, CourseStat> grouped = new LinkedHashMap<String, CourseStat>();
        for (StudentScore row : rows) {
            String courseName = row.getCourseName();
            if (courseName == null || courseName.trim().isEmpty()) {
                continue;
            }
            String key = courseName.trim();
            CourseStat stat = grouped.get(key);
            if (stat == null) {
                stat = new CourseStat(key);
                grouped.put(key, stat);
            }
            stat.addScore(row);
        }

        for (CourseStat stat : grouped.values()) {
            stat.getScores().sort(SCORE_DESC);
        }
        return new ArrayList<CourseStat>(grouped.values());
    }
}
