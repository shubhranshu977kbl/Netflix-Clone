package com.netflixclone.servlet;

import com.netflixclone.dao.MovieDAO;
import com.netflixclone.dao.WatchlistDAO;
import com.netflixclone.model.User;
import com.netflixclone.util.JsonUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Collections;

/** GET list, POST add (movieId), DELETE remove (movieId) for "My List". */
@WebServlet("/api/watchlist")
public class WatchlistServlet extends HttpServlet {

    private final WatchlistDAO watchlistDAO = new WatchlistDAO();
    private final MovieDAO movieDAO = new MovieDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            JsonUtil.write(resp, 200, movieDAO.findWatchlist(userId(req)));
        } catch (SQLException e) {
            log("Loading watchlist failed", e);
            JsonUtil.error(resp, 500, "Could not load your list.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Integer movieId = parseId(req, resp);
        if (movieId == null) return;
        try {
            watchlistDAO.add(userId(req), movieId);
            JsonUtil.write(resp, 200, Collections.singletonMap("message", "Added."));
        } catch (SQLException e) {
            log("Add to watchlist failed", e);
            JsonUtil.error(resp, 500, "Could not add to your list.");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Integer movieId = parseId(req, resp);
        if (movieId == null) return;
        try {
            watchlistDAO.remove(userId(req), movieId);
            JsonUtil.write(resp, 200, Collections.singletonMap("message", "Removed."));
        } catch (SQLException e) {
            log("Remove from watchlist failed", e);
            JsonUtil.error(resp, 500, "Could not remove from your list.");
        }
    }

    private int userId(HttpServletRequest req) {
        return ((User) req.getSession().getAttribute("user")).getId();
    }

    private Integer parseId(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            return Integer.parseInt(req.getParameter("movieId"));
        } catch (NumberFormatException e) {
            JsonUtil.error(resp, 400, "Invalid movieId.");
            return null;
        }
    }
}
