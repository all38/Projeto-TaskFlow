package com.allyson.backend.login.service;

import java.util.Date;
import java.util.UUID;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration-ms}")
    private long expirationMs;

    private SecretKey chave() {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
    }

    // Gera o token guardando o frontendId do usuário como "subject"
    public String gerar(UUID frontendId, String email) {
        Date agora = new Date();
        return Jwts.builder()
                .subject(frontendId.toString())
                .claim("email", email)
                .issuedAt(agora)
                .expiration(new Date(agora.getTime() + expirationMs))
                .signWith(chave())
                .compact();
    }

    // Valida e devolve o frontendId. Lança exceção se for inválido ou expirado.
    public UUID validarEObterId(String token) {
        String subject = Jwts.parser()
                .verifyWith(chave())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
        return UUID.fromString(subject);
    }

    public boolean valido(String token) {
        try {
            validarEObterId(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }
}