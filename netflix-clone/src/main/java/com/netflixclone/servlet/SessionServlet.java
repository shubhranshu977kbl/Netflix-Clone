package com.netflixclone.servlet;

import com.netflixclone.model.User;
import com.netflixclone.util.JsonUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/** GET /api/me returns the logged-in user, or 401. POST /api/logout ends the session. */
@WebServlet({"/api/me", "/api/logout"})
public class SessionServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("user");
        if (user == null) {
            JsonUtil.error(resp, 401, "Not logged in.");
        } else {
            JsonUtil.write(resp, 200, user);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session != null) session.invalidate();
        JsonUtil.write(resp, 200, java.util.Collections.singletonMap("message", "Logged out."));
    }
}
