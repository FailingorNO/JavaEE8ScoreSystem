package com.example.dao;

import com.example.entity.StudentScore;

import java.sql.Timestamp;
import java.util.List;

/**
 * 成绩表 DAO（重构后）：继承 BaseDao，只写「SQL + 行映射」。
 *
 * 所有 SQL 均为完整常量，查询条件使用 PreparedStatement 的 ? 占位符；
 * 用户输入只作为 bind 参数传入，不参与 SQL 拼接。
 */
public class StudentScoreDao extends BaseDao {

    private static final String SQL_FIND_ALL =
            "SELECT id, student_no, student_name, course_name, score, created_at FROM student_score ORDER BY id DESC";

    private static final String SQL_FIND_BY_KEYWORD =
            "SELECT id, student_no, student_name, course_name, score, created_at FROM student_score WHERE student_no LIKE ? OR student_name LIKE ? OR course_name LIKE ? ORDER BY id DESC";

    private static final String SQL_INSERT =
            "INSERT INTO student_score (student_no, student_name, course_name, score) VALUES (?, ?, ?, ?)";

    private static final String SQL_EXISTS =
            "SELECT COUNT(*) FROM student_score WHERE student_no = ? AND course_name = ?";

    /** 一行 → 一个实体；Lambda 实现 RowMapper，编译后与匿名内部类等价。 */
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

    /** 列表查询：不传关键字查全部，传了按学号 / 姓名 / 课程模糊匹配。 */
    public List<StudentScore> findAll(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return queryList(SQL_FIND_ALL, MAPPER);
        }
        // 这里只拼参数值，不拼 SQL；实际绑定由 BaseDao 通过 PreparedStatement 完成。
        String like = "%" + keyword.trim() + "%";
        return queryList(SQL_FIND_BY_KEYWORD, MAPPER, like, like, like);
    }

    /** 新增一条记录，返回主键，并顺手回填到实体上。 */
    public long insert(StudentScore score) {
        long id = insert(SQL_INSERT, score.getStudentNo(), score.getStudentName(),
                score.getCourseName(), score.getScore());
        score.setId(id);
        return id;
    }

    /** 业务校验用：同一学号 + 同一课程是否已存在。 */
    public boolean exists(String studentNo, String courseName) {
        return count(SQL_EXISTS, studentNo, courseName) > 0;
    }
}
