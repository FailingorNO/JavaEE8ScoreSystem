package com.example.presenter;

import com.example.entity.StudentScore;
import com.example.service.ScoreService;
import com.example.service.ServiceException;
import com.example.view.ScoreListView;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

/**
 * 成绩列表页 Presenter。
 *
 * <p>把原先写在 ScoreListServlet 里的「取参数 → 调 Service → 出错降级 → 设属性 → 转发」
 * 整段搬到 Presenter：控制器只剩一行调用，Presenter 只和 ScoreListView 接口打交道。</p>
 */
public class ScoreListPresenter {

    private final ScoreListView view;
    private final ScoreService scoreService;

    public ScoreListPresenter(ScoreListView view, ScoreService scoreService) {
        this.view = view;
        this.scoreService = scoreService;
    }

    /** GET /scores[?keyword=xxx] */
    public void onLoad() throws IOException {
        String keyword = view.param("keyword");
        String message = view.param("msg");

        List<StudentScore> scores;
        String error = null;
        try {
            scores = scoreService.list(keyword);
        } catch (ServiceException e) {
            // 查询失败不跳错误页：把提示带到页面上，列表降级为空
            error = e.getMessage();
            scores = Collections.emptyList();
        }

        view.renderList(scores, keyword == null ? "" : keyword.trim(),
                message == null ? "" : message, error);
    }
}
