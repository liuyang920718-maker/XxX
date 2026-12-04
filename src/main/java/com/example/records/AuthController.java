package com.example.records;

import jakarta.servlet.http.HttpSession;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {
    private final JdbcTemplate jdbc;
    private final PasswordEncoder encoder;
    public AuthController(JdbcTemplate jdbc, PasswordEncoder encoder) { this.jdbc = jdbc; this.encoder = encoder; }

    @GetMapping("/login") String login(HttpSession session, Model model) {
        model.addAttribute("username", session.getAttribute("failedUsername"));
        session.removeAttribute("failedUsername");
        return "login";
    }
    @GetMapping("/register") String register() { return "register"; }

    @PostMapping("/register")
    String register(@RequestParam(defaultValue = "") String username, @RequestParam(defaultValue = "") String password,
                    @RequestParam(defaultValue = "") String confirm, Model model) {
        username = username.trim();
        model.addAttribute("username", username);
        if (!username.matches("[A-Za-z0-9_]{3,32}")) model.addAttribute("usernameError", "账号须为 3–32 位英文字母、数字或下划线。");
        if (password.length() < 8 || password.length() > 72 || password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72)
            model.addAttribute("passwordError", "密码须为 8–72 个字符，且 UTF-8 编码不超过 72 字节。");
        if (!password.equals(confirm)) model.addAttribute("confirmError", "两次输入的密码不一致。");
        if (model.containsAttribute("usernameError") || model.containsAttribute("passwordError") || model.containsAttribute("confirmError")) return "register";
        try {
            jdbc.update("INSERT INTO site_user (username, password_hash) VALUES (?, ?)", username, encoder.encode(password));
        } catch (DuplicateKeyException e) {
            model.addAttribute("usernameError", "账号已存在，请使用其他账号。");
            return "register";
        }
        return "redirect:/login?registered";
    }
}
