package com.example.presenter;

import com.example.view.View;

import java.io.IOException;

/**
 * 注销 Presenter。
 *
 * <p>会话管理三件事的第三件：<b>销毁</b>会话。
 * 用 invalidate() 而不是 removeAttribute()，这样 SessionID 与里面所有属性一起作废。</p>
 *
 * <p>注销后必须重定向，不能转发：否则地址栏仍是 /logout，刷新会再次触发注销。</p>
 */
public class LogoutPresenter {

    private final View view;

    public LogoutPresenter(View view) {
        this.view = view;
    }

    /** GET /logout */
    public void onLogout() throws IOException {
        view.invalidateSession();
        view.redirect("/login?msg=logout");
    }
}
