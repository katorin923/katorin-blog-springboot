package com.lwyatt.repository.mapper;

import com.lwyatt.pojo.Article;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ArticleMapper {
    List<Article> listAll();

    Article findById(@Param("id") Long id);
    List<Article> listLatest(@Param("limit") int limit);
    int insert(Article article);
    int update(Article article);
    int deleteById(@Param("id") Long id);
}
