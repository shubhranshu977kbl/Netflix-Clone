package com.netflixclone.servlet;

import com.netflixclone.dao.UserDAO;
import com.netflixclone.model.User;
import com.netflixclone.util.JsonUtil;
import com.netflixclone.util.PasswordUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/api/login")
public class LoginServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String email = req.getParameter("email") == null ? "" : req.getParameter("email").trim().toLowerCase();
        String password = req.getParameter("password") == null ? "" : req.getParameter("password");

        try {
            User user = userDAO.findByEmail(email);
            if (user == null || !PasswordUtil.matches(password, user.getSalt(), user.getPasswordHash())) {
                JsonUtil.error(resp, 401, "Incorrect email or password.");
                return;
            }
            // Prevent session fixation: discard any old session, start a new one
            HttpSession old = req.getSession(false);
            if (old != null) old.invalidate();
            HttpSession session = req.getSession(true);
            session.setAttribute("user", user);
            session.setMaxInactiveInterval(30 * 60);
            JsonUtil.write(resp, 200, user);
        } catch (SQLException e) {
            log("Login failed", e);
            JsonUtil.error(resp, 500, "Server error. Please try again.");
        }
    }
}
