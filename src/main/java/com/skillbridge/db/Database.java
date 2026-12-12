package com.skillbridge.db;

import java.sql.*;

public final class Database {
    private static String url, user, password;
    private Database() {}

    public static void configure() throws Exception {
        var p = new java.util.Properties();
        try (var in = Database.class.getResourceAsStream("/db.properties")) {
            if (in == null) throw new IllegalStateException("db.properties not found");
            p.load(in);
        }
        url = p.getProperty("db.url");
        user = p.getProperty("db.user");
        password = p.getProperty("db.password");
        try (Connection c = get(); Statement s = c.createStatement()) {
            s.executeUpdate("""
                CREATE TABLE IF NOT EXISTS users(
                  id INT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(100) NOT NULL,
                  email VARCHAR(160) NOT NULL UNIQUE, password_hash VARCHAR(300) NOT NULL,
                  salt VARCHAR(100) NOT NULL, department VARCHAR(100) DEFAULT 'CSE',
                  bio VARCHAR(500) DEFAULT '', role VARCHAR(20) DEFAULT 'STUDENT',
                  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)
                """);
            s.executeUpdate("""
                CREATE TABLE IF NOT EXISTS skills(
                  id INT AUTO_INCREMENT PRIMARY KEY, user_id INT NOT NULL,
                  title VARCHAR(120) NOT NULL, category VARCHAR(80) DEFAULT 'Other',
                  level VARCHAR(30) DEFAULT 'Beginner', skill_type VARCHAR(20) DEFAULT 'TEACH',
                  description VARCHAR(500) DEFAULT '', created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                  FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE CASCADE)
                """);
            s.executeUpdate("""
                CREATE TABLE IF NOT EXISTS exchange_requests(
                  id INT AUTO_INCREMENT PRIMARY KEY, skill_id INT NOT NULL,
                  requester_id INT NOT NULL, owner_id INT NOT NULL,
                  message VARCHAR(500) DEFAULT '', status VARCHAR(30) DEFAULT 'PENDING',
                  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                  FOREIGN KEY(skill_id) REFERENCES skills(id) ON DELETE CASCADE,
                  FOREIGN KEY(requester_id) REFERENCES users(id) ON DELETE CASCADE,
                  FOREIGN KEY(owner_id) REFERENCES users(id) ON DELETE CASCADE)
                """);
            s.executeUpdate("""
                CREATE TABLE IF NOT EXISTS notifications(
                  id INT AUTO_INCREMENT PRIMARY KEY, user_id INT NOT NULL,
                  body VARCHAR(500) NOT NULL, is_read BOOLEAN DEFAULT FALSE,
                  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                  FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE CASCADE)
                """);
            s.executeUpdate("""
                CREATE TABLE IF NOT EXISTS messages(
                  id INT AUTO_INCREMENT PRIMARY KEY, sender_id INT NOT NULL,
                  receiver_id INT NOT NULL, body VARCHAR(1000) NOT NULL,
                  is_read BOOLEAN DEFAULT FALSE, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                  FOREIGN KEY(sender_id) REFERENCES users(id) ON DELETE CASCADE,
                  FOREIGN KEY(receiver_id) REFERENCES users(id) ON DELETE CASCADE)
                """);
        }
    }

    public static Connection get() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    public static String getUrl() {
        return url == null ? "" : url;
    }

    public static boolean testConnection() {
        try (Connection c = get()) {
            return c != null && !c.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
}
