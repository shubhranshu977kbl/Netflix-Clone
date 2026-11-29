package com.netflixclone.dao;

import com.netflixclone.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class WatchlistDAO {

    public void add(int userId, int movieId) throws SQLException {
        String sql = "INSERT IGNORE INTO watchlist (user_id, movie_id) VALUES (?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, movieId);
            ps.executeUpdate();
        }
    }

    public void remove(int userId, int movieId) throws SQLException {
        String sql = "DELETE FROM watchlist WHERE user_id = ? AND movie_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, movieId);
            ps.executeUpdate();
        }
    }
}
