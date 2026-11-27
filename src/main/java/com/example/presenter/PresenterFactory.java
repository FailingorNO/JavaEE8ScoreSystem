package com.example.presenter;

import com.example.service.CourseService;
import com.example.service.ScoreService;
import com.example.service.UserService;
import com.example.view.CourseStatsView;
import com.example.view.LoginView;
import com.example.view.ScoreAddView;
import com.example.view.ScoreListView;
import com.example.view.View;

/**
 * Presenter 工厂：控制器只找它要 Presenter，不自己 new Service。
 *
 * <p>这样做的好处：Service 的创建集中在一处，将来给 Service 加依赖（比如换连接池、
 * 加事务管理器）只改这里；控制器不受影响，Presenter 的构造参数也保持稳定。</p>
 *
 * <p>注意这里没有做成静态单例 Service：Service 本身无状态，每次新建成本很低，
 * 而共享实例会引入并发与生命周期问题，对这门课的项目来说不值得。</p>
 */
public final class PresenterFactory {

    private PresenterFactory() {
    }

    public static LoginPresenter login(LoginView view) {
        return new LoginPresenter(view, new UserService());
    }

    public static LogoutPresenter logout(View view) {
        return new LogoutPresenter(view);
    }

    public static ScoreListPresenter scoreList(ScoreListView view) {
        return new ScoreListPresenter(view, new ScoreService());
    }

    public static ScoreAddPresenter scoreAdd(ScoreAddView view) {
        return new ScoreAddPresenter(view, new ScoreService());
    }

    public static CourseStatsPresenter courseStats(CourseStatsView view) {
        return new CourseStatsPresenter(view, new CourseService());
    }
}
