package com.example.service;

import com.example.dao.DaoException;
import com.example.dao.StudentScoreDao;
import com.example.entity.StudentScore;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * 成绩业务层（重构后）。
 *
 * 重构前后对比：
 *   - 前：每个方法都 try { ... } catch (SQLException e) { e.printStackTrace(); throw ... }
 *         —— 只有“包装异常”一句有用，printStackTrace 还把错误吞成了控制台文字；
 *   - 后：DAO 已把 SQLException 转成 DaoException，这里只在真正需要换措辞的地方
 *         捕获一次，并且不再 printStackTrace（日志交给容器统一输出）。
 *   - 校验规则集中在本类：Servlet 不再判断“成绩是否 0~100”，页面也不再重复写。
 */
public class ScoreService {

    private static final BigDecimal MIN_SCORE = BigDecimal.ZERO;
    private static final BigDecimal MAX_SCORE = new BigDecimal("100");

    private final StudentScoreDao dao = new StudentScoreDao();

    /** 列表查询：DAO 出错会抛 DaoException，交给 web.xml 里的错误页统一呈现。 */
    public List<StudentScore> list(String keyword) {
        return dao.findAll(keyword);
    }

    /**
     * 新增成绩：先做业务校验，全部通过才落库。
     * 校验规则：学号/姓名/课程不能为空，学号格式、成绩 0~100、同一学生同一课程不可重复。
     */
    public StudentScore create(String studentNo, String studentName, String courseName, String scoreText) {
        String no = trim(studentNo);
        String name = trim(studentName);
        String course = trim(courseName);
        String scoreValue = trim(scoreText);

        if (no.isEmpty()) {
            throw new ServiceException("学号不能为空");
        }
        if (!no.matches("[0-9A-Za-z]{4,20}")) {
            throw new ServiceException("学号格式不正确：只能是 4~20 位数字或字母");
        }
        if (name.isEmpty()) {
            throw new ServiceException("姓名不能为空");
        }
        if (name.length() > 20) {
            throw new ServiceException("姓名过长：最多 20 个字符");
        }
        if (course.isEmpty()) {
            throw new ServiceException("课程名称不能为空");
        }
        if (course.length() > 40) {
            throw new ServiceException("课程名称过长：最多 40 个字符");
        }
        if (scoreValue.isEmpty()) {
            throw new ServiceException("成绩不能为空");
        }

        BigDecimal score;
        try {
            score = new BigDecimal(scoreValue);
        } catch (NumberFormatException e) {
            throw new ServiceException("成绩必须是数字，例如 88 或 88.5");
        }
        if (score.compareTo(MIN_SCORE) < 0 || score.compareTo(MAX_SCORE) > 0) {
            throw new ServiceException("成绩必须在 0 ~ 100 之间");
        }
        if (score.scale() > 2) {
            throw new ServiceException("成绩最多保留 2 位小数");
        }

        try {
            if (dao.exists(no, course)) {
                throw new ServiceException("该学号在《" + course + "》已有成绩记录，请勿重复录入");
            }
            StudentScore entity = new StudentScore(no, name, course, score.setScale(2, RoundingMode.HALF_UP));
            dao.insert(entity);
            return entity;
        } catch (DaoException e) {
            // 数据库层面失败：换成用户能看懂的措辞，原始异常仍作为 cause 保留给日志
            throw new ServiceException("保存成绩失败，请稍后重试（数据库写入异常）", e);
        }
    }

    private static String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
