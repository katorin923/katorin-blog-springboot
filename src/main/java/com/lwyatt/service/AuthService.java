package com.lwyatt.service;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface AuthService {
    boolean login(String username, String password, 
                  HttpServletRequest request, HttpServletResponse response);

    void logout(HttpServletRequest request, HttpServletResponse response);
    //检查用户是否已登录
    boolean isLoggedIn(HttpServletRequest request);
    //验证管理员密码
    boolean verifyAdminPassword(String password);
}
