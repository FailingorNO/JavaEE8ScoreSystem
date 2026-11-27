package com.example.presenter;

import com.example.entity.SysUser;
import com.example.service.ServiceException;
import com.example.service.UserService;
import com.example.util.SessionKeys;
import com.example.view.LoginView;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 登录页 Presenter（MVP 中的 P）。
 *
 * <p>职责边界：</p>
 * <ul>
 *   <li>判断「已登录要不要直接跳走」；</li>
 *   <li>调用 UserService 完成身份校验（Model 层的业务规则，Presenter 不重复实现）；</li>
 *   <li>登录成功后写入会话、换 SessionID、设置超时；</li>
 *   <li>决定跳转目标，并做 open redirect 校验；</li>
 *   <li>失败时把「用户名 + 错误提示」交给 View 回填。</li>
 * </ul>
 *
 * <p>它不认识 HttpServletRequest，也不认识 login.jsp；这两者之间的翻译在
 * {@link com.example.view.ServletView} 里完成。</p>
 */
public class LoginPresenter {

    /** 会话闲置超时：30 分钟，与 web.xml 的 session-timeout 保持一致。 */
    private static final int SESSION_TIMEOUT_SECONDS = 30 * 60;

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static final String DEFAULT_TARGET = "/scores?msg=loginOk";

    private final LoginView view;
    private final UserService userService;

    public LoginPresenter(LoginView view, UserService userService) {
        this.view = view;
        this.userService = userService;
    }

    /** GET /login：已登录直接去列表，未登录显示空表单。 */
    public void onGet() throws IOException {
        if (view.sessionAttr(SessionKeys.LOGIN_USER) != null) {
            view.redirect("/scores");
            return;
        }
        view.renderForm(null, null);
    }

    /** POST /login：校验账号口令，成功则建立会话并跳转，失败则回填表单。 */
    public void onPost() throws IOException {
        String username = view.param("username");
        String password = view.param("password");
        String target = view.param("target");

        SysUser user;
        try {
            user = userService.login(username, password);
        } catch (ServiceException e) {
            view.renderForm(username, e.getMessage());
            return;
        }

        // 防会话固定攻击：先确保会话存在，再换一个新的 SessionID，旧 ID 立即作废
        view.changeSessionId();
        view.setSessionAttr(SessionKeys.LOGIN_USER, user);
        // 存格式化后的字符串：JSP 里 ${sessionScope.loginTime} 直接可用
        view.setSessionAttr(SessionKeys.LOGIN_TIME, LocalDateTime.now().format(TIME_FORMAT));
        view.setSessionTimeout(SESSION_TIMEOUT_SECONDS);

        view.redirect(resolveTarget(target));
    }

    /**
     * 回到用户原本想去的页面，但只接受「本应用内的绝对路径」：
     * 以 / 开头、不以 // 开头（//evil.com 会被浏览器当成外站跳转）。
     */
    private String resolveTarget(String target) {
        if (target == null || target.isEmpty()) {
            return DEFAULT_TARGET;
        }
        String path = target;
        String contextPath = view.contextPath();
        // 浏览器可能传来已带上下文路径的地址，去掉后再判断
        if (path.startsWith(contextPath + "/")) {
            path = path.substring(contextPath.length());
        }
        if (path.startsWith("/") && !path.startsWith("//")) {
            return path;
        }
        return DEFAULT_TARGET;
    }
}
