// Game.java'daki import satırınla aynı olmalı
package com.mariogame.db;

  import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * Oyuncu skoru, can sayısı ve oyun durumu bilgisini tutar,
 * hem de skor veritabanına kaydeder.
 */
public class ScoreManager {
    private int score = 0;
    private int lives = 1;
    private boolean gameOver = false;
    private boolean gameWon  = false;

    // --- Getter’lar ---
    public int getScore()        { return score; }
    public int getLives()        { return lives; }
    public boolean isGameOver()  { return gameOver; }
    public boolean isGameWon()   { return gameWon;  }

    // --- Setter’lar (Game.java’dan kullanılanlar) ---
    public void setGameOver(boolean flag) { this.gameOver = flag; }
    public void setGameWon (boolean flag) { this.gameWon  = flag; }

    // --- Skor ve can yönetimi ---
    public void increaseScore(int delta)  { score += delta; }
    public void decreaseLife() {
        lives--;
        if (lives <= 0) {
            gameOver = true;
        }
    }

    // --- Veritabanına kaydetme metodu ---
    public void saveScore(String playerName, int finalScore) {
        String sql = "INSERT INTO scores (player_name, score) VALUES (?, ?)";

        // JDBC Driver yükle (çoğu durumda otomatik ama garanti olsun)
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("JDBC Driver bulunamadı!");
            e.printStackTrace();
            return;
        }

        // Bağlantıyı aç ve INSERT yap
        try (Connection conn = DriverManager.getConnection(
                    DBConfig.URL, DBConfig.USER, DBConfig.PASS);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, playerName);
            stmt.setInt   (2, finalScore);

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                System.out.println("Skor veritabanına kaydedildi: " 
                                    + playerName + " -> " + finalScore);
            } else {
                System.err.println("Skor kaydetme başarısız!");
            }

        } catch (SQLException ex) {
            System.err.println("Veritabanı hatası: " + ex.getMessage());
            ex.printStackTrace();
        }
        DBConfig.insertScore(playerName, finalScore);
    }
}
