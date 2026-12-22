package com.lwyatt.controller.admin;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
//负责跳转功能，没啥好说的
public class AdminDashboardController {

    @GetMapping({"", "/", "/home"})
    public String dashboard() {
        return "redirect:/admin/articles";
    }

    @GetMapping("/dashboard")
    public String dashboardAlias() {
        return "redirect:/admin/articles";
    }
}
