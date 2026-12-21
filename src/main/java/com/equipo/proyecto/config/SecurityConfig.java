package com.equipo.proyecto.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        AuthenticationSuccessHandler successHandler = (request, response, authentication) -> {
            String destination = hasRole(authentication, "ROLE_PERSONAL")
                    || hasRole(authentication, "ROLE_ADMIN") ? "/personal" : "/cliente";
            response.sendRedirect(request.getContextPath() + destination);
        };
        AuthenticationFailureHandler failureHandler = (request, response, exception) -> {
            String destination = "personal".equals(request.getParameter("portal"))
                    ? "/login-personal?error"
                    : "/?error";
            response.sendRedirect(request.getContextPath() + destination);
        };

        http.authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/login-personal", "/registro", "/css/**", "/error").permitAll()
                .requestMatchers("/cliente/**").hasRole("USER")
                .requestMatchers("/personal/**").hasAnyRole("PERSONAL", "ADMIN")
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated())
            .formLogin(form -> form
                    .loginPage("/")
                    .loginProcessingUrl("/login")
                    .successHandler(successHandler)
                    .failureHandler(failureHandler)
                    .permitAll())
            .logout(logout -> logout.logoutSuccessUrl("/"));
        return http.build();
    }

    private boolean hasRole(Authentication authentication, String role) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> role.equals(authority.getAuthority()));
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
