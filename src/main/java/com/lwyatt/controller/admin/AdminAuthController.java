package com.lwyatt.controller.admin;

import com.lwyatt.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
//此控制器用于登录逻辑判断
public class AdminAuthController {
    //依旧注入
    private final AuthService authService;

    public AdminAuthController(AuthService authService) {
        this.authService = authService;
    }
    //登录页面，requestparam为？系列，pathvariable为直接/{id}获取，requestbody为请求体，json格式等，requestheader为请求头，cookie等信息,modelattribute为模型属性，用于传递数据
    @GetMapping("/admin/login")
    public String loginPage(
            @RequestParam(value = "error", required = false) String error,
            @RequestParam(value = "logout", required = false) String logout,
            Model model)
            //传入默认值，避免空指针异常
    {
        if ("1".equals(error)) {
            model.addAttribute("loginError", true);
        }
        if ("1".equals(logout)) {
            model.addAttribute("logoutSuccess", true);
        }
        return "admin/login";
    }
    //登录提交为post，判断用户名密码是否正确
    @PostMapping({"/admin/login", "/login"})
    public String login(
            @RequestParam("username") String username,
            @RequestParam("password") String password,
            HttpServletRequest request,
            HttpServletResponse response) {
//调用service层方法
        if (authService.login(username, password, request, response)) {
            return "redirect:/admin/dashboard";
        }
        return "redirect:/admin/login?error=1";
    }
    //退出登录，调用service层方法
    @GetMapping({"/admin/logout", "/quit"})
    public String logout(HttpServletRequest request, HttpServletResponse response) {
        authService.logout(request, response);
        return "redirect:/admin/login?logout=1";
    }
}
