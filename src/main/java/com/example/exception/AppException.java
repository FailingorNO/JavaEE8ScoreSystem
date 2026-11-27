package com.example.exception;

/**
 * 统一异常基类：所有「业务上能解释、页面上能展示」的异常都从这里继承。
 *
 * 为什么继承 RuntimeException 而不是 Exception？
 *   - 继承受检异常（Exception）时，DAO → Service → Servlet 每一层签名都要 throws，
 *     真正处理不了的地方也被迫写 catch，异常处理代码就被摊平成了重复代码；
 *   - 继承 RuntimeException 后，只有真正想处理的那一层才写 try-catch，
 *     其余层层上抛，最后由 web.xml 的 <error-page> 统一渲染。
 *
 * 这一处父子关系就是实验三「统一异常处理方式」的核心：一张网，而不是每层各一张。
 */
public class AppException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public AppException(String message) {
        super(message);
    }

    public AppException(String message, Throwable cause) {
        super(message, cause);
    }
}
