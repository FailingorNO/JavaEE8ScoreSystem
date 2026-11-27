package com.example.view;

import java.io.IOException;

/**
 * 登录页视图契约。
 *
 * <p>Presenter 只负责「算」：校验是否已登录、调用 UserService、决定跳到哪里；
 * 具体怎么把提示和回填值画到页面上，由实现类负责。</p>
 */
public interface LoginView extends View {

    /**
     * 渲染登录页。
     *
     * @param username 登录失败时回填的用户名，无则传 null
     * @param error    登录失败的提示文字，无则传 null
     */
    void renderForm(String username, String error) throws IOException;
}
