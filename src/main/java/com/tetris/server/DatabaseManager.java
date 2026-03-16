package com.tetris.server;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import com.tetris.common.messages.LeaderboardResponse.LeaderboardEntry;

public class DatabaseManager {
    private static DatabaseManager instance;
    private HikariDataSource dataSource;

    private DatabaseManager() {}

    public static DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    public void init() {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(env("TETRIS_DB_URL", "jdbc:postgresql://localhost:5432/tetris_db?currentSchema=public"));
        config.setUsername(env("TETRIS_DB_USER", "postgres"));
        config.setPassword(env("TETRIS_DB_PASSWORD", "12345"));
        config.setMaximumPoolSize(10);
        dataSource = new HikariDataSource(config);
    }

    private static String env(String name, String fallback) {
        String value = System.getenv(name);
        return (value == null || value.isEmpty()) ? fallback : value;
    }

    public int authenticateUser(String username, String password) {
        String sql = "SELECT id FROM users WHERE username = ? AND password_hash = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("id");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    public int createUser(String username, String password) {
        String sql = "INSERT INTO users (username, password_hash) VALUES (?, ?) RETURNING id";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    public int getHighScore(int userId) {
        String sql = "SELECT COALESCE(MAX(score), 0) FROM games WHERE user_id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {}
        return 0;
    }

    public int getGamesPlayed(int userId) {
        String sql = "SELECT COUNT(*) FROM games WHERE user_id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {}
        return 0;
    }

    public void saveGame(int userId, int score, int linesCleared, int level, long seed) {
        System.out.println("[DEBUG] saveGame called: userId=" + userId + ", score=" + score + ", lines=" + linesCleared + ", level=" + level + ", seed=" + seed);
        String sql = "INSERT INTO games (user_id, score, lines_cleared, final_level, seed) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, score);
            stmt.setInt(3, linesCleared);
            stmt.setInt(4, level);
            stmt.setLong(5, seed);
            int rows = stmt.executeUpdate();
            System.out.println("[DEBUG] Inserted rows: " + rows);
        } catch (SQLException e) {
            System.err.println("[ERROR] Failed to save game: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public int[] getUserStats(int userId) {
        int highScore = getHighScore(userId);
        int gamesPlayed = getGamesPlayed(userId);
        return new int[]{highScore, gamesPlayed};
    }

    public List<LeaderboardEntry> getLeaderboard() {
        List<LeaderboardEntry> list = new ArrayList<>();
        String sql = "SELECT u.username, MAX(g.score) as best_score, MAX(g.played_at) as last_played " +
                "FROM games g JOIN users u ON g.user_id = u.id " +
                "GROUP BY u.id ORDER BY best_score DESC LIMIT 100";
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String username = rs.getString("username");
                int score = rs.getInt("best_score");
                String date = rs.getString("last_played");
                list.add(new LeaderboardEntry(username, score, date != null ? date : ""));
            }
        } catch (SQLException e) {}
        return list;
    }
}