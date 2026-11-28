package org.example.util;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.io.InputStream;
import java.sql.*;
import java.util.Properties;

public class JdbcUtils {

    private JdbcUtils(){}

    private static String driverClass;
    private static String url;
    private static String user;
    private static String password;

    private static HikariDataSource dataSource;

    static {
        try {
            Properties props = new Properties();
            InputStream in=JdbcUtils.class
                    .getClassLoader()
                    .getResourceAsStream("jdbc.properties");
            if (in==null){
                throw new RuntimeException("找不到 jdbc.properties 配置文件！");
            }
            props.load(in);

            // 一. 创建 Hikari 配置
            HikariConfig config = new HikariConfig();
            config.setDriverClassName(props.getProperty("jdbc.driver"));
            config.setJdbcUrl(props.getProperty("jdbc.url"));
            config.setUsername(props.getProperty("jdbc.username"));
            config.setPassword(props.getProperty("jdbc.password"));

            // 二. 读取池子参数（带默认值）
            config.setMaximumPoolSize(Integer.parseInt(props.getProperty("jdbc.pool.maximumPoolSize", "10")));
            config.setMinimumIdle(Integer.parseInt(props.getProperty("jdbc.pool.minimumIdle", "2")));
            config.setConnectionTimeout(Long.parseLong(props.getProperty("jdbc.pool.connectionTimeout", "30000")));

            // 三. 初始化连接池
            dataSource = new HikariDataSource(config);
            System.out.println("✅ HikariCP 连接池初始化成功！");

        }catch (Exception e){
            e.printStackTrace();
            throw new RuntimeException("初始化 HikariCP 连接池失败", e);
        }
    }

    // 获取连接（从池子借用）
    public static Connection getConnection() {
        try {
            return dataSource.getConnection();
        } catch (SQLException e) {
            throw new RuntimeException("从 HikariCP 获取数据库连接失败", e);
        }
    }
    // 释放连接（重载）
    public static void closeConnection(ResultSet resultSet, Statement statement, Connection connection) {
        try {
            if (resultSet != null) {
                resultSet.close();
            }
            if (statement != null) {
                statement.close();
            }
            // 在 HikariCP 中，close() 是把连接归还给池子，而不是真正断开 TCP
            if (connection != null) {
                connection.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    public static void closeConnection(Statement statement, Connection connection) {
        closeConnection(null, statement, connection);
    }


    // ==================== 事务管理辅助方法 ====================

    // 开启事务
    public static void beginTransaction(Connection conn) throws SQLException {
        if (conn != null) {
            conn.setAutoCommit(false);
        }
    }

    // 提交事务
    public static void commit(Connection conn) {
        if (conn != null) {
            try {
                conn.commit();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    // 回滚事务
    public static void rollback(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    // 恢复状态并归还连接
    public static void closeTransaction(Connection conn) {
        if (conn != null) {
            try {
                conn.setAutoCommit(true); // 恢复自动提交，防止污染池子中的连接
                conn.close();             // 归还给池子
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }



}
