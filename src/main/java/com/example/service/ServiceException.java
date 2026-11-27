package com.example.service;

import com.example.exception.AppException;

/**
 * 业务校验失败 / 数据访问失败时抛出，message 直接可以展示到页面上。
 *
 * 继承 AppException 后，ServiceException、DaoException 归到同一棵树：
 *   AppException
 *     ├─ DaoException      数据访问（SQL 出错、连不上库）
 *     └─ ServiceException  业务规则（成绩不在 0~100、重复录入、密码错误…）
 * web.xml 只需针对 AppException 配一张错误页，就覆盖了两类异常。
 */
public class ServiceException extends AppException {

    private static final long serialVersionUID = 1L;

    public ServiceException(String message) {
        super(message);
    }

    public ServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
