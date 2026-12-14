package com.placement.tests.utils;

import java.sql.*;

/** Small JDBC helper for database verification in tests. */
public final class DBUtil {

    private DBUtil() { }

    private static Connection connect() throws SQLException {
        return DriverManager.getConnection(Config.get("DB_URL"), Config.get("DB_USER"), Config.get("DB_PASSWORD"));
    }

    private static PreparedStatement prepare(Connection con, String sql, Object... params) throws SQLException {
        PreparedStatement ps = con.prepareStatement(sql);
        for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
        return ps;
    }

    /** Runs a query that returns a single number, e.g. SELECT COUNT(*) ... */
    public static int count(String sql, Object... params) {
        try (Connection con = connect(); PreparedStatement ps = prepare(con, sql, params);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /** Runs a query that returns a single text value, or null when there is no row. */
    public static String value(String sql, Object... params) {
        try (Connection con = connect(); PreparedStatement ps = prepare(con, sql, params);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getString(1) : null;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /** Runs INSERT / UPDATE / DELETE. */
    public static int update(String sql, Object... params) {
        try (Connection con = connect(); PreparedStatement ps = prepare(con, sql, params)) {
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
