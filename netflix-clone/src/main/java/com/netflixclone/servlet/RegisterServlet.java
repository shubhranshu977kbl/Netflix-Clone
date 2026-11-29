package com.netflixclone.servlet;

import com.netflixclone.dao.UserDAO;
import com.netflixclone.model.User;
import com.netflixclone.util.JsonUtil;
import com.netflixclone.util.PasswordUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Collections;

@WebServlet("/api/register")
public class RegisterServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String name = trim(req.getParameter("name"));
        String email = trim(req.getParameter("email")).toLowerCase();
        String password = req.getParameter("password");

        if (name.isEmpty() || !email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            JsonUtil.error(resp, 400, "Enter a valid name and email.");
            return;
        }
        if (password == null || password.length() < 6) {
            JsonUtil.error(resp, 400, "Password must be at least 6 characters.");
            return;
        }

        try {
            if (userDAO.emailExists(email)) {
                JsonUtil.error(resp, 409, "An account with this email already exists.");
                return;
            }
            String salt = PasswordUtil.generateSalt();
            User user = new User(name, email, PasswordUtil.hash(password, salt), salt);
            userDAO.create(user);
            JsonUtil.write(resp, 201, Collections.singletonMap("message", "Account created."));
        } catch (SQLException e) {
            log("Register failed", e);
            JsonUtil.error(resp, 500, "Server error. Please try again.");
        }
    }

    private static String trim(String s) { return s == null ? "" : s.trim(); }
}
