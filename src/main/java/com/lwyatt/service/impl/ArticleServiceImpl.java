package com.lwyatt.service.impl;
import com.lwyatt.repository.mapper.ArticleMapper;
import com.lwyatt.pojo.Article;
import com.lwyatt.service.ArticleService;
import org.springframework.stereotype.Service;
import java.util.List;
@Service
public class ArticleServiceImpl implements ArticleService {
    private final ArticleMapper articleMapper;

    public ArticleServiceImpl(ArticleMapper articleMapper) {
        this.articleMapper = articleMapper;
    }

    @Override
    public List<Article> listArticles( ) {
        return articleMapper.listAll();
    }

    @Override
    public Article getById(Long id) {
        if (id == null) {
            return null;
        }
        return articleMapper.findById(id);
    }

    @Override
    public List<Article> listLatest(int limit) {
        int safeLimit = limit <= 0 ? 3 : limit;
        return articleMapper.listLatest(safeLimit);
    }

    @Override
    public void createArticle(Article article) {
        if (article == null) {
            return;
        }
        normalizeArticle(article);
        articleMapper.insert(article);
    }

    @Override
    public void updateArticle(Article article) {
        if (article == null || article.getId() == null) {
            return;
        }
        normalizeArticle(article);
        articleMapper.update(article);
    }

    @Override
    public void deleteArticle(Long id) {
        if (id == null) {
            return;
        }
        articleMapper.deleteById(id);
    }

    private void normalizeArticle(Article article) {
        if (article.getTags() == null) {
            article.setTags(new String[0]);
        }
    }
}
