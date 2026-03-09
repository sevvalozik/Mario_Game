package com.mariogame.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class DBConfig {
    public static final String URL  = "jdbc:mysql://localhost:3306/mariogame?useTimezone=true&serverTimezone=UTC";
    public static final String USER = "root";
    public static final String PASS = "1234";

    /** 
     * Skor tablosuna hem player_name hem de score alanlarını ekler.
     */
    public static void insertScore(String playerName, int score) {
        String sql = "INSERT INTO scores (player_name, score) VALUES (?, ?)";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            // MUTLAKA bu iki parametreyi ayarlayın:
            stmt.setString(1, playerName);
            stmt.setInt   (2, score);

            stmt.executeUpdate();
            System.out.println("DBConfig: Skor kaydedildi -> " + playerName + ": " + score);

        } catch (SQLException ex) {
            System.err.println("DB hata: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

	public static void createTableIfNotExists() {
		// TODO Auto-generated method stub
		
	}
}
