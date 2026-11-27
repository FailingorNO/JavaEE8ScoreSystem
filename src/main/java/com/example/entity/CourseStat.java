package com.example.entity;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * 课程统计实体：一门课对应一个 CourseStat。
 * scores 中保存该课程下的所有成绩记录，且按分数从高到低排列。
 */
public class CourseStat {

    private final String courseName;
    private final List<StudentScore> scores = new ArrayList<StudentScore>();

    private BigDecimal sum = BigDecimal.ZERO;
    private BigDecimal max;
    private BigDecimal min;
    private int scoreCount;

    public CourseStat(String courseName) {
        this.courseName = courseName;
    }

    public String getCourseName() {
        return courseName;
    }

    public List<StudentScore> getScores() {
        return scores;
    }

    public void addScore(StudentScore score) {
        if (score == null) {
            return;
        }
        scores.add(score);

        BigDecimal value = score.getScore();
        if (value == null) {
            return;
        }
        scoreCount++;
        sum = sum.add(value);
        if (max == null || value.compareTo(max) > 0) {
            max = value;
        }
        if (min == null || value.compareTo(min) < 0) {
            min = value;
        }
    }

    public int getStudentCount() {
        return scores.size();
    }

    public BigDecimal getAverageScore() {
        if (scoreCount == 0) {
            return BigDecimal.ZERO.setScale(2);
        }
        return sum.divide(BigDecimal.valueOf(scoreCount), 2, RoundingMode.HALF_UP);
    }

    public BigDecimal getMaxScore() {
        return max;
    }

    public BigDecimal getMinScore() {
        return min;
    }
}
