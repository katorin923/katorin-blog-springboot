package com.lwyatt.controller.blog;

import com.lwyatt.pojo.Article;
import com.lwyatt.service.ArticleService;
import com.lwyatt.service.MarkdownService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ArticleController {

    private final ArticleService articleService;
    private final MarkdownService markdownService;
    public ArticleController(ArticleService articleService, MarkdownService markdownService) {
        this.articleService = articleService;
        this.markdownService = markdownService;
    }

    @GetMapping("/articles")
    public String list(@RequestParam(value = "notFound", required = false) String notFound, Model model) {
        if ("1".equals(notFound)) {
            model.addAttribute("notFound", true);
        }
        model.addAttribute("articleList", articleService.listArticles());
        return "blog/list";
    }

    @GetMapping("/articles/{id}")
    public String detail(@PathVariable("id") Long id, Model model) {
        Article article = articleService.getById(id);
        if (article == null) {
            return "redirect:/articles?notFound=1";
        }
        //将内容单独拿出来去转html
        String contentHtml = markdownService.toHtml(article.getContent());
        model.addAttribute("article", article);
        model.addAttribute("contentHtml", contentHtml);
        return "blog/detail";
    }

    //兼容的遗留路由
    @GetMapping("/blog/articles")
    public String legacyList() {
        return "redirect:/articles";
    }

    @GetMapping("/blog/article/{id}")
    public String legacyDetail(@PathVariable("id") Long id) {
        return "redirect:/articles/" + id;
    }
}
