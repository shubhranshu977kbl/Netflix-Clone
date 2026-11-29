package com.netflixclone.dao;

import com.netflixclone.model.Movie;
import com.netflixclone.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MovieDAO {

    /**
     * Lists movies, optionally filtered by genre and/or title search.
     * Each movie is flagged with whether it is in the given user's watchlist.
     */
    public List<Movie> findAll(int userId, String genre, String query) throws SQLException {
        StringBuilder sql = new StringBuilder(
            "SELECT m.*, (w.movie_id IS NOT NULL) AS in_list " +
            "FROM movies m LEFT JOIN watchlist w ON w.movie_id = m.id AND w.user_id = ? WHERE 1=1");
        List<String> params = new ArrayList<>();
        if (genre != null && !genre.isEmpty()) {
            sql.append(" AND m.genre = ?");
            params.add(genre);
        }
        if (query != null && !query.isEmpty()) {
            sql.append(" AND m.title LIKE ?");
            params.add("%" + query + "%");
        }
        sql.append(" ORDER BY m.genre, m.rating DESC");

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            ps.setInt(1, userId);
            for (int i = 0; i < params.size(); i++) ps.setString(i + 2, params.get(i));
            return readAll(ps);
        }
    }

    public List<Movie> findWatchlist(int userId) throws SQLException {
        String sql = "SELECT m.*, TRUE AS in_list FROM movies m " +
                     "JOIN watchlist w ON w.movie_id = m.id WHERE w.user_id = ? ORDER BY w.added_at DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            return readAll(ps);
        }
    }

    private List<Movie> readAll(PreparedStatement ps) throws SQLException {
        List<Movie> movies = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Movie m = new Movie();
                m.setId(rs.getInt("id"));
                m.setTitle(rs.getString("title"));
                m.setDescription(rs.getString("description"));
                m.setGenre(rs.getString("genre"));
                m.setReleaseYear(rs.getInt("release_year"));
                m.setRating(rs.getDouble("rating"));
                m.setPosterUrl(rs.getString("poster_url"));
                m.setFeatured(rs.getBoolean("featured"));
                m.setInWatchlist(rs.getBoolean("in_list"));
                movies.add(m);
            }
        }
        return movies;
    }
}
