package com.allyson.backend.login.component;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.allyson.backend.login.service.JwtService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    public JwtFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    // Rotas públicas: o filtro nem tenta validar token nelas
    // @Override
    // protected boolean shouldNotFilter(HttpServletRequest request) {
    // String path = request.getServletPath();
    // return path.equals("/auth/login")
    // || (path.equals("/usuarios") && request.getMethod().equals("POST"));
    // }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return request.getServletPath().equals("/auth/login");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
            FilterChain chain) throws ServletException, IOException {

        String header = request.getHeader("Authorization");

        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);

            try {
                if (jwtService.valido(token)) {
                    UUID frontendId = jwtService.validarEObterId(token);
                    var auth = new UsernamePasswordAuthenticationToken(frontendId, null, List.of());
                    SecurityContextHolder.getContext().setAuthentication(auth);
                }
            } catch (RuntimeException e) {
                // Token malformado/expirado: segue como anônimo.
                // O .anyRequest().authenticated() devolve o 401 em JSON.
                SecurityContextHolder.clearContext();
            }
        }

        chain.doFilter(request, response);
    }
}