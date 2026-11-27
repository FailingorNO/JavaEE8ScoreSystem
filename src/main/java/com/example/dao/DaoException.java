package com.example.dao;

import com.example.exception.AppException;

/**
 * 数据访问异常：BaseDao 把 SQLException 统一转成它，message 里带上出错的 SQL。
 * Service 层不需要知道 SQLException 长什么样，也就不会出现到处 catch SQLException 的重复代码。
 */
public class DaoException extends AppException {

    private static final long serialVersionUID = 1L;

    public DaoException(String message) {
        super(message);
    }

    public DaoException(String message, Throwable cause) {
        super(message, cause);
    }
}
