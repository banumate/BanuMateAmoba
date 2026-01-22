package hu.beadando.amoba;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class HighScoreRepository {

    private static final String JDBC_URL = "jdbc:h2:~/highscore-db;AUTO_SERVER=TRUE";

    private static final String USER = "sa";
    private static final String PASSWORD = "";

    public HighScoreRepository() {
        initDatabase();
    }

    private void initDatabase() {
        try (Connection conn = DriverManager.getConnection(JDBC_URL, USER, PASSWORD);
             Statement stmt = conn.createStatement()) {

            String sql = "CREATE TABLE IF NOT EXISTS highscore (" +
                    "player_name VARCHAR(100) PRIMARY KEY," +
                    "wins INT NOT NULL" +
                    ")";
            stmt.execute(sql);
        } catch (SQLException e) {
            System.err.println("Nem sikerült inicializálni az adatbázist: " + e.getMessage());
        }
    }

    public void incrementWin(String playerName) {
        try (Connection conn = DriverManager.getConnection(JDBC_URL, USER, PASSWORD)) {
            String updateSql = "UPDATE highscore SET wins = wins + 1 WHERE player_name = ?";
            try (PreparedStatement update = conn.prepareStatement(updateSql)) {
                update.setString(1, playerName);
                int rows = update.executeUpdate();
                if (rows == 0) {
                    String insertSql = "INSERT INTO highscore (player_name, wins) VALUES (?, ?)";
                    try (PreparedStatement insert = conn.prepareStatement(insertSql)) {
                        insert.setString(1, playerName);
                        insert.setInt(2, 1);
                        insert.executeUpdate();
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Nem sikerült frissíteni a high score-t: " + e.getMessage());
        }
    }

    public List<HighScoreRow> getHighScores() {
        List<HighScoreRow> result = new ArrayList<>();
        String sql = "SELECT player_name, wins FROM highscore ORDER BY wins DESC, player_name ASC";

        try (Connection conn = DriverManager.getConnection(JDBC_URL, USER, PASSWORD);
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String name = rs.getString("player_name");
                int wins = rs.getInt("wins");
                result.add(new HighScoreRow(name, wins));
            }
        } catch (SQLException e) {
            System.err.println("Nem sikerült lekérdezni a high score-t: " + e.getMessage());
        }

        return result;
    }
}
