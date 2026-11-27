package com.example.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * 数据源工具类：只负责“拿到一个 Connection”，不掺业务逻辑。
 * 配置从 classpath:db.properties 读取，换机器只改配置文件，不动代码。
 */
public final class DBUtil {

    private static final String URL;
    private static final String USERNAME;
    private static final String PASSWORD;

    static {
        Properties props = new Properties();
        try (InputStream in = DBUtil.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in == null) {
                throw new IllegalStateException("classpath 下找不到 db.properties");
            }
            props.load(in);
        } catch (IOException e) {
            throw new ExceptionInInitializerError("读取 db.properties 失败：" + e.getMessage());
        }

        URL = props.getProperty("jdbc.url");
        USERNAME = props.getProperty("jdbc.username");
        PASSWORD = props.getProperty("jdbc.password");
        String driver = props.getProperty("jdbc.driver", "com.mysql.cj.jdbc.Driver");

        // JDBC 4 起驱动可自动注册，这里显式加载：驱动缺失时启动即报错，比运行时才炸更好排查
        try {
            Class.forName(driver);
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError("MySQL 驱动加载失败，请检查 pom.xml 是否引入 " + driver);
        }
    }

    private DBUtil() {
    }

    /**
     * 每次调用返回一条新连接；由调用方（DAO）在 try-with-resources 中负责关闭。
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }
}
