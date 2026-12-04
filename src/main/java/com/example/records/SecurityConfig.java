package com.example.records;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;

@Configuration
public class SecurityConfig {
    @Bean PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean UserDetailsService users(JdbcTemplate jdbc) {
        return username -> jdbc.query("SELECT username, password_hash FROM site_user WHERE username = ?",
            (rs, row) -> User.withUsername(rs.getString(1)).password(rs.getString(2)).roles("USER").build(), username)
            .stream().findFirst().orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }

    @Bean SecurityFilterChain security(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> auth.requestMatchers("/login", "/register", "/style.css", "/search.js", "/auth.js", "/error").permitAll().anyRequest().authenticated())
            .exceptionHandling(errors -> errors.authenticationEntryPoint((request, response, exception) ->
                response.sendRedirect(request.getContextPath() + (request.getRequestedSessionId() != null && !request.isRequestedSessionIdValid() ? "/login?expired" : "/login"))))
            .formLogin(form -> form.loginPage("/login").failureHandler((request, response, exception) -> {
                String username = request.getParameter("username");
                if (username != null) {
                    request.getSession().setAttribute("failedUsername", username.substring(0, Math.min(username.length(), 32)));
                }
                new SimpleUrlAuthenticationFailureHandler("/login?error").onAuthenticationFailure(request, response, exception);
            }).defaultSuccessUrl("/", true).permitAll())
            .logout(logout -> logout.logoutSuccessUrl("/login?logout").invalidateHttpSession(true).deleteCookies("JSESSIONID"))
            .sessionManagement(session -> session.sessionFixation(fix -> fix.changeSessionId()).invalidSessionUrl("/login?expired"))
            .headers(headers -> headers.cacheControl(Customizer.withDefaults()));
        return http.build();
    }
}
