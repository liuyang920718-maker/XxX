package com.example.records;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc
class AuthenticationTests {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @Autowired PasswordEncoder encoder;

    @Test void registrationLoginAndLogout() throws Exception {
        String name = "user" + System.nanoTime();
        mvc.perform(get("/")).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login"));
        mvc.perform(post("/register").param("username", name).param("password", "password123").param("confirm", "password123"))
            .andExpect(status().is3xxRedirection());
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM site_user WHERE username=?", Integer.class, name));
        mvc.perform(post("/register").with(csrf()).param("username", name).param("password", "password123").param("confirm", "password123"))
            .andExpect(redirectedUrl("/login?registered"));
        String hash = jdbc.queryForObject("SELECT password_hash FROM site_user WHERE username=?", String.class, name);
        assertNotEquals("password123", hash); assertTrue(encoder.matches("password123", hash));
        mvc.perform(post("/register").with(csrf()).param("username", name).param("password", "password123").param("confirm", "password123"))
            .andExpect(status().isOk()).andExpect(content().string(containsString("账号已存在")));
        mvc.perform(post("/login").with(csrf()).param("username", name).param("password", "wrongpassword"))
            .andExpect(redirectedUrl("/login?error"));
        MockHttpSession session = new MockHttpSession(); String oldId = session.getId();
        var result = mvc.perform(post("/login").session(session).with(csrf()).param("username", name).param("password", "password123"))
            .andExpect(status().is3xxRedirection()).andReturn();
        MockHttpSession loggedIn = (MockHttpSession) result.getRequest().getSession(false);
        assertNotEquals(oldId, loggedIn.getId());
        mvc.perform(get("/").session(loggedIn)).andExpect(status().isOk()).andExpect(content().string(containsString("星河旅人")));
        mvc.perform(post("/logout").session(loggedIn)).andExpect(status().isForbidden());
        mvc.perform(post("/logout").session(loggedIn).with(csrf())).andExpect(redirectedUrl("/login?logout"));
        mvc.perform(get("/")).andExpect(status().is3xxRedirection());
    }

    @Test void failedLoginPreservesOnlyEscapedUsernameOnce() throws Exception {
        var failure = mvc.perform(post("/login").with(csrf()).param("username", "name\"<test>").param("password", "secret-password"))
            .andExpect(redirectedUrl("/login?error")).andReturn();
        MockHttpSession session = (MockHttpSession) failure.getRequest().getSession(false);
        mvc.perform(get("/login").param("error", "").session(session))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("name&quot;&lt;test&gt;")))
            .andExpect(content().string(not(containsString("secret-password"))));
        mvc.perform(get("/login").session(session))
            .andExpect(content().string(not(containsString("name&quot;&lt;test&gt;"))));
    }

    @Test void validatesFieldsAndRejectsInvalidSession() throws Exception {
        mvc.perform(post("/register").with(csrf()).param("username", "!").param("password", "short").param("confirm", "different"))
            .andExpect(status().isOk()).andExpect(content().string(containsString("账号须为")))
            .andExpect(content().string(containsString("密码须为"))).andExpect(content().string(containsString("两次输入")));
        mvc.perform(get("/").with(request -> { request.setRequestedSessionId("expired-session"); request.setRequestedSessionIdValid(false); return request; }))
            .andExpect(redirectedUrl("/login?expired"));
    }
}
