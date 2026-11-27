package com.example.dao;

import com.example.entity.StudentScore;

import java.sql.Timestamp;
import java.util.List;

/**
 * 课程 DAO：从 student_score 表读取成绩数据，供课程统计使用。
 * 当前库没有独立的 course 表，课程名从成绩记录中去重得到。
 */
public class CourseDao extends BaseDao {

    private static final String COLUMNS =
            "id, student_no, student_name, course_name, score, created_at";

    private static final RowMapper<StudentScore> MAPPER = rs -> {
        StudentScore score = new StudentScore();
        score.setId(rs.getLong("id"));
        score.setStudentNo(rs.getString("student_no"));
        score.setStudentName(rs.getString("student_name"));
        score.setCourseName(rs.getString("course_name"));
        score.setScore(rs.getBigDecimal("score"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) {
            score.setCreatedAt(ts.toLocalDateTime());
        }
        return score;
    };

    /**
     * 查询全部成绩记录，先按课程名排序，再按分数从高到低排序。
     * Service 层会按课程名分组，从而得到不重复的课程列表。
     */
    public List<StudentScore> findAllScoresForStats() {
        String sql = "SELECT " + COLUMNS + " FROM student_score"
                + " ORDER BY course_name ASC, score DESC, id DESC";
        return queryList(sql, MAPPER);
    }
}
