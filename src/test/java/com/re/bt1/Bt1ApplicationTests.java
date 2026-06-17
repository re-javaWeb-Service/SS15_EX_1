package com.re.bt1;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class Bt1ApplicationTests {

    @Autowired
    private WebApplicationContext wac;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(this.wac).apply(springSecurity()).build();
    }

    @Test
    void contextLoads() {
    }

    @Test
    void testHomepagePermitAll() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string("Welcome to SmartRetail Hub Homepage"));
    }

    @Test
    void testPublicProductsPermitAll() throws Exception {
        mockMvc.perform(get("/public/products"))
                .andExpect(status().isOk())
                .andExpect(content().string("List of public"));
    }

    @Test
    void testUserProfileWithoutAuthRedirectsToLogin() throws Exception {
        mockMvc.perform(get("/user/profile"))
                .andExpect(status().is3xxRedirection()); // Form login redirects to /login
    }

    @Test
    void testUserProfileWithUserRoleSuccess() throws Exception {
        mockMvc.perform(get("/user/profile").with(user("user").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(content().string("User profile page"));
    }

    @Test
    void testUserProfileWithAdminRoleSuccess() throws Exception {
        mockMvc.perform(get("/user/profile").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().string("User profile page"));
    }

    @Test
    void testAdminOrdersWithoutAuthRedirectsToLogin() throws Exception {
        mockMvc.perform(get("/admin/orders"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void testAdminOrdersWithUserRoleForbidden() throws Exception {
        mockMvc.perform(get("/admin/orders").with(user("user").roles("USER")))
                .andExpect(status().isForbidden()); // 403 Forbidden
    }

    @Test
    void testAdminOrdersWithAdminRoleSuccess() throws Exception {
        mockMvc.perform(get("/admin/orders").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().string("List of all Orders(ADMIN only)"));
    }
}
