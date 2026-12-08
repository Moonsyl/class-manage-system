package com.classmanage.util;

import java.io.InputStream;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * 数据库工具类：统一管理连接与通用的 增删改查
 */
public class DBUtil {

    private static String URL;
    private static String USER;
    private static String PWD;

    static {
        try (InputStream in = DBUtil.class.getClassLoader().getResourceAsStream("db.properties")) {
            Properties p = new Properties();
            p.load(in);
            URL = p.getProperty("jdbc.url");
            USER = p.getProperty("jdbc.username");
            PWD = p.getProperty("jdbc.password");
            Class.forName(p.getProperty("jdbc.driver"));
        } catch (Exception e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PWD);
    }

    /** 通用的 增 / 删 / 改，返回受影响行数 */
    public static int update(String sql, Object... params) {
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            bind(ps, params);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("SQL执行失败: " + sql, e);
        }
    }

    /** 通用的查询，把每一行交给 handler 处理，汇总结果返回 */
    public static <T> List<T> query(String sql, RowMapper<T> mapper, Object... params) {
        List<T> list = new ArrayList<>();
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                int i = 0;
                while (rs.next()) {
                    list.add(mapper.mapRow(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("SQL查询失败: " + sql, e);
        }
    }

    private static void bind(PreparedStatement ps, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
    }

    /** 行映射函数式接口（配合 lambda 使用） */
    @FunctionalInterface
    public interface RowMapper<T> {
        T mapRow(ResultSet rs) throws SQLException;
    }
}
