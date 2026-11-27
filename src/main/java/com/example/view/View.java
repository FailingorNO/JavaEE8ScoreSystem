package com.example.view;

import java.io.IOException;

/**
 * 视图基础契约（MVP 中的 View 层）。
 *
 * <p>设计要点：Presenter 只依赖这个接口，不依赖 HttpServletRequest / HttpServletResponse，
 * 因此业务编排逻辑可以脱离 Web 容器单独测试；真正的 Servlet API 调用全部集中到
 * {@link ServletView} 这个适配器里。</p>
 *
 * <p>只放「所有页面都用得上」的能力；页面自己的语义操作（例如「把成绩列表画出来」）
 * 由各自的子接口声明，见 {@link LoginView}、{@link ScoreListView}、{@link ScoreAddView}、
 * {@link CourseStatsView}。</p>
 */
public interface View {

    /** 读取请求参数，不存在返回 null。 */
    String param(String name);

    /** 设置 request 作用域属性。 */
    void set(String key, Object value);

    /** 读取 session 属性；没有会话或没有该属性时返回 null。 */
    Object sessionAttr(String key);

    /** 写入 session 属性（会自动创建会话）。 */
    void setSessionAttr(String key, Object value);

    /** 防会话固定：换一个新的 SessionID，旧 ID 立即作废（要求会话已存在）。 */
    void changeSessionId();

    /** 设置会话闲置超时（秒）。 */
    void setSessionTimeout(int seconds);

    /** 销毁整个会话（注销用）。 */
    void invalidateSession();

    /** 应用的上下文路径，例如 /JavaEE8Project。 */
    String contextPath();

    /** 转发到应用内的 JSP（路径以 / 开头，相对上下文根）。 */
    void forward(String jsp) throws IOException;

    /** 重定向到应用内的地址（传 /scores 这类相对上下文根的路径，由实现补上下文路径）。 */
    void redirect(String path) throws IOException;

    /** 当前请求是否为 POST。 */
    boolean isPost();
}
