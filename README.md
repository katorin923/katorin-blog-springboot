# 凛 · BLOG

[开发笔记 · 从 Markdown 到博客页面](https://katorinfun.com/articles/2)　[全部项目](https://katorinfun.com/projects)

一个用 Spring Boot 和 Thymeleaf 写的个人博客。文章保留 Markdown 原文，阅读时由服务端转成 HTML。后台同时维护项目简介、封面和代码仓库链接。

## 从源码开始看

- [文章页](src/main/java/com/lwyatt/controller/blog/ArticleController.java) 按 ID 读取内容，对旧版地址做重定向，找不到文章时回到列表。
- [正文渲染](src/main/java/com/lwyatt/service/impl/MarkdownServiceImpl.java) 使用 CommonMark。页面脚本根据标题生成侧栏目录。
- [数据访问](src/main/resources/mapper) 通过 MyBatis 读写 MySQL，文章标签使用自定义类型转换器。
- [后台](src/main/java/com/lwyatt/controller/admin) 负责文章编辑、项目封面上传与登录。登录状态由服务端 Session 保存。

## 在本机运行

准备 JDK 21、MySQL 8 和 Maven 3.9。也可以用仓库中的 Maven Wrapper 代替已安装的 Maven。

1. 创建空的 `mvc_blog` 数据库，字符集使用 `utf8mb4`。项目的 SQL 映射显式引用这个库名。首次启动使用 `dev` 配置，它会运行[建表脚本](src/main/resources/sql/article_schema.sql)。
2. 通过终端或 IDE 配置本机的数据库和管理员账号。以下为 Bash 示例，密码仅在终端提示时输入。

```bash
export BLOG_DB_USER='blog_dev'
export BLOG_ADMIN_USER='editor'
read -rs -p 'MySQL password: ' BLOG_DB_PASSWORD && echo
read -rs -p 'Admin password: ' BLOG_ADMIN_PASSWORD && echo
export BLOG_DB_PASSWORD BLOG_ADMIN_PASSWORD
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

3. 打开 [本机后台](http://127.0.0.1:8080/admin/login) 发布第一篇文章，再到[首页](http://127.0.0.1:8080/)查看。其他入口为 `/articles` 和 `/projects`。如未设置管理员账号或密码，后台登录会保持关闭。

## 测试

```bash
./mvnw test
```

测试使用内存 H2 数据库，覆盖应用启动、文章与首页路由、登录页、后台权限和跳转。

## 版本说明

这是原 Spring Boot 版本的本地演示代码。公开版用环境变量提供账号配置，默认只监听本机，使用文字标记代替个人头像，不含站点文章、个人联系方式、备案信息、项目上传文件或数据库备份。生产站点另行维护。
