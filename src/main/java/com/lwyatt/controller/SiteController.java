package com.lwyatt.controller;

import com.lwyatt.pojo.Article;
import com.lwyatt.service.ArticleService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class SiteController {
    private final ArticleService articleService;
    public SiteController(ArticleService articleService) {
        this.articleService = articleService;
    }
    @GetMapping({"/", "/welcome"})
    public String home(Model model) {
        List<Article> articles = articleService.listLatest(3);
        model.addAttribute("latestArticles", articles);

        return "blog/home";
    }

    @GetMapping("/blog")
    public String legacyBlogHome() {
        return "redirect:/";
    }

    @GetMapping("/index")
    public String legacyIndex(
            @RequestParam(value = "error", required = false) String error,
            @RequestParam(value = "logout", required = false) String logout) {
        StringBuilder target = new StringBuilder("redirect:/admin/login");
        boolean hasQuery = false;
        if ("1".equals(error)) {
            target.append(hasQuery ? "&" : "?").append("error=1");
            hasQuery = true;
        }
        if ("1".equals(logout)) {
            target.append(hasQuery ? "&" : "?").append("logout=1");
        }
        return target.toString();
    }
}
