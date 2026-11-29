package com.netflixclone.servlet;

import com.netflixclone.dao.MovieDAO;
import com.netflixclone.model.User;
import com.netflixclone.util.JsonUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

/** GET /api/movies?genre=Action&q=night */
@WebServlet("/api/movies")
public class MoviesServlet extends HttpServlet {

    private final MovieDAO movieDAO = new MovieDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User user = (User) req.getSession().getAttribute("user");
        try {
            JsonUtil.write(resp, 200,
                movieDAO.findAll(user.getId(), req.getParameter("genre"), req.getParameter("q")));
        } catch (SQLException e) {
            log("Loading movies failed", e);
            JsonUtil.error(resp, 500, "Could not load movies.");
        }
    }
}
