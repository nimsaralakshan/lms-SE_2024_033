package lms.dao;

import lms.exception.DataAccessException;
import java.sql.*;

public final class Database {
    private Database() { }

    private static String url() {
        return System.getProperty("lms.db.url", "jdbc:sqlite:lms.db");
    }

    public static Connection getConnection() throws SQLException {
        Connection con = DriverManager.getConnection(url());
        if (url().startsWith("jdbc:sqlite:")) {
            // SQLite needs this on every connection to check foreign keys
            try (Statement st = con.createStatement()) {
                st.execute("PRAGMA foreign_keys = ON");
            }
        }
        return con;
    }

    public static void init() {
        String[] tables = {
                "CREATE TABLE IF NOT EXISTS items (id VARCHAR(20) PRIMARY KEY,"
                        + " type VARCHAR(10) NOT NULL, title VARCHAR(200) NOT NULL,"
                        + " detail VARCHAR(200) NOT NULL)",
                "CREATE TABLE IF NOT EXISTS members (id VARCHAR(20) PRIMARY KEY,"
                        + " name VARCHAR(100) NOT NULL, type VARCHAR(10) NOT NULL)",
                "CREATE TABLE IF NOT EXISTS loans (item_id VARCHAR(20) NOT NULL,"
                        + " member_id VARCHAR(20) NOT NULL, borrowed_at VARCHAR(30) NOT NULL,"
                        + " returned_at VARCHAR(30), PRIMARY KEY (item_id, borrowed_at),"
                        + " FOREIGN KEY (item_id) REFERENCES items(id),"
                        + " FOREIGN KEY (member_id) REFERENCES members(id))"
        };
        try (Connection con = getConnection(); Statement st = con.createStatement()) {
            for (String sql : tables) {
                st.execute(sql);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not create the tables", e);
        }
    }
}