package com.example.dao;

import com.example.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * 公共数据访问基类（实验三「抽取公共数据库工具类」的落点）。
 *
 * 重构前：每个 DAO 方法都重复 4 件事 —— 拿连接、设参数、遍历结果集、finally 关资源，
 *         一个文件写 4 遍，异常还得各写一次 catch。
 * 重构后：以上骨架只在这里出现，子类只提供「SQL + 行映射」两样东西。
 *
 * 资源关闭全部交给 try-with-resources（JDK 7+），按“后开先关”自动关闭，不需要 finally。
 * SQL 一律 PreparedStatement 占位符，参数由 bind() 顺序绑定，天然防注入。
 */
public abstract class BaseDao {

    /** 查多行：SQL + 行映射（+ 可选参数）。 */
    protected <T> List<T> queryList(String sql, RowMapper<T> mapper, Object... params) {
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                List<T> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapper.map(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DaoException("查询失败：" + sql, e);
        }
    }

    /** 查一行：没有匹配返回 null，调用方不用再判空集合。 */
    protected <T> T queryOne(String sql, RowMapper<T> mapper, Object... params) {
        List<T> list = queryList(sql, mapper, params);
        return list.isEmpty() ? null : list.get(0);
    }

    /** 统计：常用于存在性判断（count(*) 比 select 全表省内存）。 */
    protected long count(String sql, Object... params) {
        Long value = queryOne(sql, rs -> rs.getLong(1), params);
        return value == null ? 0L : value;
    }

    /** 增删改：返回受影响行数。 */
    protected int update(String sql, Object... params) {
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bind(ps, params);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("更新失败：" + sql, e);
        }
    }

    /** 插入并返回数据库生成的主键（自增 id）。 */
    protected long insert(String sql, Object... params) {
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, params);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
            throw new DaoException("插入成功但未取得主键：" + sql);
        } catch (SQLException e) {
            throw new DaoException("插入失败：" + sql, e);
        }
    }

    /** 按顺序把参数绑到 1..n 个 ? 上，null 也原样交给驱动。 */
    private void bind(PreparedStatement ps, Object[] params) throws SQLException {
        if (params == null) {
            return;
        }
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
    }
}
