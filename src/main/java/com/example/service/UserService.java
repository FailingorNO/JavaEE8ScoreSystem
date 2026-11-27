package com.example.service;

import com.example.dao.DaoException;
import com.example.dao.SysUserDao;
import com.example.entity.SysUser;
import com.example.util.PasswordUtil;

/**
 * 用户业务层：只负责「校验用户名密码」，不碰 HttpSession ——
 * 把 Session 放进 Service 会让业务层绑死 Web 容器，这层必须保持可单测。
 * 谁负责写 Session？LoginServlet。这就是分层边界。
 */
public class UserService {

    private final SysUserDao userDao = new SysUserDao();

    /**
     * 登录校验：成功返回用户对象（已清空密码哈希），失败抛 ServiceException。
     *
     * 注意两处细节：
     *   1. 用户名不存在与密码错误返回同一句提示，避免被用来枚举账号；
     *   2. 返回前把 passwordHash 置空，防止哈希被顺手放进 Session、写进日志或带进页面。
     */
    public SysUser login(String username, String rawPassword) {
        String name = username == null ? "" : username.trim();
        String password = rawPassword == null ? "" : rawPassword;

        if (name.isEmpty()) {
            throw new ServiceException("用户名不能为空");
        }
        if (password.isEmpty()) {
            throw new ServiceException("密码不能为空");
        }

        SysUser user;
        try {
            user = userDao.findByUsername(name);
        } catch (DaoException e) {
            throw new ServiceException("登录失败：数据库连接异常，请确认 MySQL 已启动", e);
        }

        if (user == null || !user.isEnabled()) {
            throw new ServiceException("用户名或密码不正确");
        }
        if (!PasswordUtil.matches(password, user.getPasswordHash())) {
            throw new ServiceException("用户名或密码不正确");
        }

        // 登录成功：刷新最后登录时间；失败也不影响本次登录
        try {
            userDao.touchLastLogin(user.getId());
        } catch (DaoException ignored) {
            // 统计性字段，写失败不该把用户挡在门外
        }

        user.setPasswordHash(null);
        return user;
    }
}
