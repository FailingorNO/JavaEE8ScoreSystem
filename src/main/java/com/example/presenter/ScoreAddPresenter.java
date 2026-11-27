package com.example.presenter;

import com.example.service.ScoreService;
import com.example.service.ServiceException;
import com.example.view.ScoreAddView;

import java.io.IOException;
import java.net.URLEncoder;

/**
 * 新增成绩页 Presenter。
 *
 * <p>两条分支都写在这里：</p>
 * <ul>
 *   <li>保存成功 → 重定向回列表（PRG，防止刷新重复提交）；</li>
 *   <li>校验失败 → 带着原输入和错误提示回到表单页。</li>
 * </ul>
 *
 * <p>「学号必填」「分数 0~100」「同一学生同一课程不能重复」这些规则仍留在 Service 层，
 * Presenter 只负责把结果翻译成页面动作，避免出现两份互相打架的校验逻辑。</p>
 */
public class ScoreAddPresenter {

    private final ScoreAddView view;
    private final ScoreService scoreService;

    public ScoreAddPresenter(ScoreAddView view, ScoreService scoreService) {
        this.view = view;
        this.scoreService = scoreService;
    }

    /** GET /scores/add：空白表单。 */
    public void onGet() throws IOException {
        view.renderForm(null, null, null, null, null);
    }

    /** POST /scores/add：保存并跳转。 */
    public void onPost() throws IOException {
        String studentNo = view.param("studentNo");
        String studentName = view.param("studentName");
        String courseName = view.param("courseName");
        String score = view.param("score");

        try {
            scoreService.create(studentNo, studentName, courseName, score);
            String msg = URLEncoder.encode("新增成功，新记录已写入数据库", "UTF-8");
            view.redirect("/scores?msg=" + msg);
        } catch (ServiceException e) {
            view.renderForm(studentNo, studentName, courseName, score, e.getMessage());
        }
    }
}
