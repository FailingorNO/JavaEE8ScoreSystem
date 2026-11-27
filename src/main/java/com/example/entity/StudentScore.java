package com.example.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 核心实体：学生成绩记录，对应表 student_score。
 * 字段与 DDL 一一对应：id / student_no / student_name / course_name / score / created_at
 */
public class StudentScore {

    /** 及格线，页面判断与业务口径共用一处。 */
    private static final BigDecimal PASS_LINE = new BigDecimal("60");

    /** 列表页统一的时间格式，避免每个 JSP 各写一份。 */
    private static final DateTimeFormatter CREATED_AT_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private Long id;
    private String studentNo;
    private String studentName;
    private String courseName;
    private BigDecimal score;
    private LocalDateTime createdAt;

    public StudentScore() {
    }

    public StudentScore(String studentNo, String studentName, String courseName, BigDecimal score) {
        this.studentNo = studentNo;
        this.studentName = studentName;
        this.courseName = courseName;
        this.score = score;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getStudentNo() {
        return studentNo;
    }

    public void setStudentNo(String studentNo) {
        this.studentNo = studentNo;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public BigDecimal getScore() {
        return score;
    }

    public void setScore(BigDecimal score) {
        this.score = score;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * 供 EL 直接使用的「已格式化时间」。
     * JSTL 的 fmt:formatDate 只接受 java.util.Date，而实体用的是 LocalDateTime，
     * 与其在页面里做类型转换，不如在这里给一个只读 getter，页面写 ${item.createdAtText} 即可。
     */
    public String getCreatedAtText() {
        return createdAt == null ? "-" : createdAt.format(CREATED_AT_FORMAT);
    }

    /**
     * 是否不及格（低于 60 分）。JSP 里用 <c:choose> 判 ${item.failed} 控制红色样式，
     * 页面就不再出现 Java 比较逻辑。
     */
    public boolean isFailed() {
        return score != null && score.compareTo(PASS_LINE) < 0;
    }
}
