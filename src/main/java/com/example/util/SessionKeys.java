package com.example.util;

/**
 * Session 属性名集中在这里：登录、注销、过滤器、JSP 引用同一份常量，
 * 避免各处手写字符串拼错（拼错时编译不报错，只会在运行时“莫名其妙拿不到”）。
 */
public final class SessionKeys {

    /** 登录用户对象（com.example.entity.SysUser）。 */
    public static final String LOGIN_USER = "loginUser";

    /** 登录时间（已格式化的字符串 yyyy-MM-dd HH:mm:ss），页面直接 ${sessionScope.loginTime} 即可显示。 */
    public static final String LOGIN_TIME = "loginTime";

    /** 登录后要跳回的原始地址，仅在一次重定向内使用。 */
    public static final String REDIRECT_TARGET = "redirectTarget";

    private SessionKeys() {
    }
}
