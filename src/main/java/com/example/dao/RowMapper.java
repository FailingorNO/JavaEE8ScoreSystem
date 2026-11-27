package com.example.dao;

import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * 一行结果集 → 一个实体对象。
 *
 * 这是把「重复的 while (rs.next()) { new 实体; setXxx; }」抽出去的关键：
 * 每个 DAO 只写自己那张表的映射，循环、关闭资源、异常包装都在 BaseDao 里写一次。
 *
 * JDK 8 起接口只有一个抽象方法即可标 @FunctionalInterface，
 * 于是调用处能写成 lambda：queryList(sql, rs -> {...}, params)。
 */
@FunctionalInterface
public interface RowMapper<T> {

    T map(ResultSet rs) throws SQLException;
}
