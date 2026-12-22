package com.lwyatt.controller.admin;

import com.lwyatt.dto.ArticleForm;
import com.lwyatt.pojo.Article;
import com.lwyatt.service.ArticleService;
import com.lwyatt.service.AuthService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Arrays;

@Controller
@RequestMapping("/admin/articles")
//管理员文章控制器requestmapping为处理映射
public class AdminArticleController {
    //注入文章服务和认证服务
    private final ArticleService articleService;
    private final AuthService authService;
    //管理员文章控制器构造函数
    public AdminArticleController(ArticleService articleService, AuthService authService) {
        this.articleService = articleService;
        this.authService = authService;
    }

    //管理员文章控制器get映射,返回首页，admin首页为list
    @GetMapping({"", "/"})
    public String articleList(Model model) {
        model.addAttribute("articles", articleService.listArticles());
        model.addAttribute("adminView", "articles");
        return "admin/article-list";
    }
    //管理员文章控制器get映射,返回创建文章页面，admin首页为create
    //在进入时携带一个空的dto
    @GetMapping("/new")
    public String createPage(Model model) {
        model.addAttribute("articleForm", new ArticleForm());
        model.addAttribute("isEdit", false);
        //无用传入，考虑删除
        model.addAttribute("adminView", "articles");
        return "admin/article-form";
    }

    @GetMapping("/{id}/edit")
    public String editPage(@PathVariable("id") Long id,
                           RedirectAttributes redirectAttributes,
                           Model model) {
        //查找文章
        Article article = articleService.getById(id);
        if (article == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "文章不存在或已删除。");
            return "redirect:/admin/articles";
        }
        //将pojo映为dto
        model.addAttribute("articleForm", mapToForm(article));
        //th:field绑定对象，同new一样，绑定后提交内容会自动更换
        model.addAttribute("isEdit", true);
        //无用传入，考虑删除
        model.addAttribute("adminView", "articles");
        return "admin/article-form";
    }

    @PostMapping("/save")
    public String saveArticle(ArticleForm articleForm, RedirectAttributes redirectAttributes) {
        //异常处理，标题和摘要不能为空
        if (!StringUtils.hasText(articleForm.getTitle()) || !StringUtils.hasText(articleForm.getSummary())) {
            redirectAttributes.addFlashAttribute("errorMessage", "标题和摘要不能为空。");
            if (articleForm.getId() != null) {
                return "redirect:/admin/articles/" + articleForm.getId() + "/edit";
            }
            return "redirect:/admin/articles/new";
        }
        //转换回pojo
        Article article = mapToArticle(articleForm);
        //判断是创建还是更新
        if (articleForm.getId() == null) {
            articleService.createArticle(article);
            redirectAttributes.addFlashAttribute("successMessage", "文章已创建。");
        } else {
            articleService.updateArticle(article);
            redirectAttributes.addFlashAttribute("successMessage", "文章已更新。");
        }
        return "redirect:/admin/articles";
    }
    //管理员文章控制器post映射,删除文章
    @PostMapping("/{id}/delete")
    public String deleteArticle(@PathVariable("id") Long id,
                                String confirmPassword,
                                RedirectAttributes redirectAttributes) {
        //从url获取id,二次确认输入密码，如果密码错误则返回错误信息，redirectattributes是 Spring MVC 提供的“重定向携带参数”工具。
        //这里将信息带到admin首页，然后通过html判断是否显示
        if (!authService.verifyAdminPassword(confirmPassword)) {
            redirectAttributes.addFlashAttribute("errorMessage", "管理员密码错误，删除失败。");
            return "redirect:/admin/articles";
        }
        articleService.deleteArticle(id);
        redirectAttributes.addFlashAttribute("successMessage", "文章已删除。");
        return "redirect:/admin/articles";
    }
    //将pojo映为dto
    private ArticleForm mapToForm(Article article) {
        ArticleForm form = new ArticleForm();
        form.setId(article.getId());
        form.setTitle(article.getTitle());
        form.setSummary(article.getSummary());
        form.setCategory(article.getCategory());
        form.setContent(article.getContent());
        form.setTagsText(article.getTags() == null ? "" : String.join(", ", article.getTags()));
        return form;
    }
    //将dto映为pojo
    private Article mapToArticle(ArticleForm form) {
        Article article = new Article();
        article.setId(form.getId());
        article.setTitle(safeTrim(form.getTitle()));
        article.setSummary(safeTrim(form.getSummary()));
        article.setCategory(safeTrim(form.getCategory()));
        article.setContent(form.getContent() == null ? "" : form.getContent().trim());
        article.setTags(parseTags(form.getTagsText()));
        return article;
    }
    //将标签文本解析为标签数组,在mybatis中使用@Param注解传递
    private String[] parseTags(String tagsText) {
        if (!StringUtils.hasText(tagsText)) {
            return new String[0];
        }
        return Arrays.stream(tagsText.split(","))
                .map(String::trim)
                .filter(StringUtils::hasText)
                .distinct()
                .toArray(String[]::new);
    }
    //安全地对字符串进行trim操作,避免空指针异常
    private String safeTrim(String value) {
        return value == null ? "" : value.trim();
    }
}
