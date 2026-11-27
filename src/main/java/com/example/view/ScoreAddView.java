package com.example.view;

import java.io.IOException;

/**
 * 新增成绩页视图契约：既负责「首次进入的清空表单」，也负责「校验失败时带着原输入回填」。
 */
public interface ScoreAddView extends View {

    /**
     * 渲染新增表单。
     *
     * @param studentNo   学号回填值，无则 null
     * @param studentName 姓名回填值，无则 null
     * @param courseName  课程回填值，无则 null
     * @param score       分数回填值，无则 null
     * @param error       校验失败提示，无则 null
     */
    void renderForm(String studentNo, String studentName, String courseName, String score, String error)
            throws IOException;
}
