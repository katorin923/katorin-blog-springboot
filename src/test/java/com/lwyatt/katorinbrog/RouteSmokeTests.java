package com.lwyatt.katorinbrog;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class RouteSmokeTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void homeShouldOpen() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk());
    }

    @Test
    void articlesShouldOpen() throws Exception {
        mockMvc.perform(get("/articles"))
                .andExpect(status().isOk());
    }

    @Test
    void adminLoginShouldOpen() throws Exception {
        mockMvc.perform(get("/admin/login"))
                .andExpect(status().isOk());
    }

    @Test
    void adminShouldRedirectWhenNotLoggedIn() throws Exception {
        mockMvc.perform(get("/admin"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/login"));
    }

    @Test
    void adminArticlesShouldOpenWhenLoggedIn() throws Exception {
        mockMvc.perform(get("/admin/articles")
                        .sessionAttr("isLoggedIn", true)
                        .sessionAttr("username", "test-admin"))
                .andExpect(status().isOk());
    }

    @Test
    void adminDashboardShouldRedirectToArticlesWhenLoggedIn() throws Exception {
        mockMvc.perform(get("/admin/dashboard")
                        .sessionAttr("isLoggedIn", true)
                        .sessionAttr("username", "test-admin"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/articles"));
    }
}
