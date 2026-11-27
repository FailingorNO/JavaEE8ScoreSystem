package com.example.view;

import com.example.entity.StudentScore;

import java.io.IOException;
import java.util.List;

/** 成绩列表页视图契约：Presenter 交出「要显示的数据 + 要显示的提示」，页面只负责画。 */
public interface ScoreListView extends View {

    /**
     * 渲染成绩列表。
     *
     * @param scores   列表数据（查询失败时传空列表，不要传 null）
     * @param keyword  当前查询关键字，用于回填搜索框
     * @param message  成功提示（如登录成功、新增成功），无则传 ""
     * @param error    失败提示（如查询失败），无则传 null
     */
    void renderList(List<StudentScore> scores, String keyword, String message, String error)
            throws IOException;
}
