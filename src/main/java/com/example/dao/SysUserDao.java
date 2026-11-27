package com.example.dao;

import com.example.entity.SysUser;

import java.sql.Timestamp;

/**
 * 用户表 DAO：登录校验只需要「按用户名查一条」。
 * 同样继承 BaseDao，写法和 StudentScoreDao 完全一致 —— 这就是抽公共基类带来的收益。
 */
public class SysUserDao extends BaseDao {

    private static final String COLUMNS =
            "id, username, real_name, password_hash, role, enabled, last_login_at";

    private static final RowMapper<SysUser> MAPPER = rs -> {
        SysUser user = new SysUser();
        user.setId(rs.getLong("id"));
        user.setUsername(rs.getString("username"));
        user.setRealName(rs.getString("real_name"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setRole(rs.getString("role"));
        user.setEnabled(rs.getBoolean("enabled"));
        Timestamp ts = rs.getTimestamp("last_login_at");
        if (ts != null) {
            user.setLastLoginAt(ts.toLocalDateTime());
        }
        return user;
    };

    /** 按用户名查用户，查不到返回 null。 */
    public SysUser findByUsername(String username) {
        return queryOne("SELECT " + COLUMNS + " FROM sys_user WHERE username = ?", MAPPER, username);
    }

    /** 登录成功后刷新最后登录时间（演示一个最简单的 update）。 */
    public int touchLastLogin(long userId) {
        return update("UPDATE sys_user SET last_login_at = NOW() WHERE id = ?", userId);
    }
}
