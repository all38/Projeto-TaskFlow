package com.allyson.backend.jwt.service;

import java.util.Date;
import java.util.UUID;
import java.time.ZoneId;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.allyson.backend.login.dto.LoginResponse;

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

    public LoginResponse gerar(UUID frontendId, String email) {

        Date agora = new Date();
        UUID idSessao = UUID.randomUUID();
        Date expiracao = new Date(agora.getTime() + expirationMs);

        String token = Jwts.builder()
                .id(idSessao.toString())
                .subject(frontendId.toString())
                .claim("email", email)
                .issuedAt(agora)
                .expiration(expiracao)
                .signWith(chave())
                .compact();

        return new LoginResponse(
                token,
                idSessao,
                expiracao.toInstant()
                        .atZone(ZoneId.systemDefault())
                        .toLocalDateTime());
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
}