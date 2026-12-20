package com.odontoapp.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

import jakarta.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private long expiration;

    private Key signingKey;

    // ---------------------------------------------------------
    // INICIALIZAR Y VALIDAR LA CONFIGURACIÓN JWT
    // ---------------------------------------------------------

    @PostConstruct
    public void initialize() {

        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException(
                    "La clave JWT no está configurada"
            );
        }

        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);

        // HS256 requiere como mínimo 256 bits (32 bytes).
        if (keyBytes.length < 32) {
            throw new IllegalStateException(
                    "La clave JWT debe tener como mínimo 32 bytes"
            );
        }

        if (expiration <= 0) {
            throw new IllegalStateException(
                    "El tiempo de expiración JWT debe ser mayor que cero"
            );
        }

        signingKey = Keys.hmacShaKeyFor(keyBytes);
    }

    // ---------------------------------------------------------
    // GENERAR TOKEN
    // ---------------------------------------------------------

    public String generateToken(String username, String role) {

        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException(
                    "El documento del usuario es obligatorio"
            );
        }

        if (role == null || role.isBlank()) {
            throw new IllegalArgumentException(
                    "El rol del usuario es obligatorio"
            );
        }

        long issuedAt = System.currentTimeMillis();

        long expirationTime = Math.addExact(
                issuedAt,
                expiration
        );

        return Jwts.builder()
                .setSubject(username)
                .claim("role", role)
                .setIssuedAt(new Date(issuedAt))
                .setExpiration(new Date(expirationTime))
                .signWith(signingKey, SignatureAlgorithm.HS256)
                .compact();
    }

    // ---------------------------------------------------------
    // EXTRAER DOCUMENTO DEL TOKEN
    // ---------------------------------------------------------

    public String extractUsername(String token) {

        return getClaims(token).getSubject();
    }

    // ---------------------------------------------------------
    // EXTRAER ROL DEL TOKEN
    // ---------------------------------------------------------

    public String extractRole(String token) {

        return getClaims(token).get("role", String.class);
    }

    // ---------------------------------------------------------
    // VALIDAR Y OBTENER CLAIMS
    // ---------------------------------------------------------

    private Claims getClaims(String token) {

        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException(
                    "El token JWT está vacío"
            );
        }

        return Jwts.parserBuilder()
                .setSigningKey(signingKey)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
