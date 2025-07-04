package com.project.bookshelf.config;

import com.project.bookshelf.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    public JwtAuthenticationFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        System.out.println("🔥 JWT FILTER TRIGGERED");
        String header = request.getHeader("Authorization");
        System.out.println("📜 Authorization header: " + header);

        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            System.out.println("🔑 Token: " + token);
            try {
                boolean isValid = jwtUtil.validateToken(token);
                System.out.println("✅ Token validation result: " + isValid);
                if (isValid) {
                    String username = jwtUtil.getUsernameFromToken(token);
                    String role = jwtUtil.getRoleFromToken(token);
                    System.out.println("🔐 Извлечённая роль из токена: " + role);

                    if (role == null || role.isBlank()) {
                        logger.error("JWT не содержит роль или она пуста.");
                    } else {
                        logger.info("Авторизация пользователя: " + username + ", роль: " + role);
                        SimpleGrantedAuthority authority = new SimpleGrantedAuthority(role);
                        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                                username, null, Collections.singletonList(authority)
                        );
                        SecurityContextHolder.getContext().setAuthentication(auth);
                        System.out.println("🔒 Authentication set for user: " + username + " with role: " + role);
                    }
                } else {
                    System.out.println("❌ Token is invalid");
                }
            } catch (Exception e) {
                logger.error("Ошибка валидации JWT: " + e.getMessage(), e);
                System.out.println("⚠️ Exception during token validation: " + e.getMessage());
            }
        } else {
            System.out.println("🚫 No valid Authorization header found");
        }

        filterChain.doFilter(request, response);
    }
}


