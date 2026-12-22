package com.lwyatt.service;

import com.lwyatt.pojo.Article;

import java.util.List;

public interface ArticleService {
    List<Article> listArticles();
    Article getById(Long id);
    List<Article> listLatest(int limit);
    void createArticle(Article article);
    void updateArticle(Article article);
    void deleteArticle(Long id);
}
