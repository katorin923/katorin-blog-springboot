package com.lwyatt.config;

import com.lwyatt.interceptor.LoginInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;
//声明这是配置类，在这里进行配置，类似mvc的web.xml配置
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {
    //登录拦截器
    private final LoginInterceptor loginInterceptor;
    //上传目录
    private final String uploadDir;
    //注入登录拦截器和上传目录
    public WebMvcConfig(LoginInterceptor loginInterceptor,
                        @Value("${app.upload-dir:uploads}") String uploadDir) {
        this.loginInterceptor = loginInterceptor;
        this.uploadDir = uploadDir;
    }
    //添加登录拦截器
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(loginInterceptor)
                .addPathPatterns("/admin/**")
                .excludePathPatterns("/admin/login", "/admin/logout");
        //addpathpatterns为拦截的路径，excludepathpatterns为排除的路径，如果不排除，则会陷入循环
    }
    //添加资源处理程序，客户端获取时没有uploads的目录
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry)
    {
        //添加上传目录的资源处理程序
        Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(uploadPath.toUri().toString());
        //addresourcehandler为资源处理程序，addresourcelocations为资源路径，需要添加上传目录的路径

    }
}
