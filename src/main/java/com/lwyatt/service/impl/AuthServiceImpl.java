package com.lwyatt.service.impl;

import com.lwyatt.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {
    private final String adminName;
    private final String adminPassword;

    public AuthServiceImpl(@Value("${BLOG_ADMIN_USER:}") String adminName,
                           @Value("${BLOG_ADMIN_PASSWORD:}") String adminPassword) {
        this.adminName = adminName;
        this.adminPassword = adminPassword;
    }

    @Override
    public boolean login(String username, String password,
                         HttpServletRequest request, HttpServletResponse response) {
        if (adminName.isBlank() || !adminName.equals(username) || !verifyAdminPassword(password)) {
            return false;
        }
        var session = request.getSession();
        request.changeSessionId();
        session.setAttribute("username", username);
        session.setAttribute("isLoggedIn", true);
        return true;
    }

    @Override
    public void logout(HttpServletRequest request, HttpServletResponse response) {
        var session = request.getSession(false);
        if (session != null) session.invalidate();
    }

    @Override
    public boolean isLoggedIn(HttpServletRequest request) {
        var session = request.getSession(false);
        return session != null && Boolean.TRUE.equals(session.getAttribute("isLoggedIn"));
    }

    @Override
    public boolean verifyAdminPassword(String password) {
        return !adminPassword.isBlank() && adminPassword.equals(password);
    }
}
