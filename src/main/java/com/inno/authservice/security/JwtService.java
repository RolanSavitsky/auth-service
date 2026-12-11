package com.inno.authservice.security;

import com.inno.authservice.entity.Credentials;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class JwtService {

    private final RsaKeyProvider keys;
    private final long accessExpirationMs;
    private final long refreshExpirationMs;

    public JwtService(RsaKeyProvider keys,
                      @Value("${jwt.access-expiration-ms}") long accessExpirationMs,
                      @Value("${jwt.refresh-expiration-ms}") long refreshExpirationMs) {

        this.keys = keys;
        this.accessExpirationMs = accessExpirationMs;
        this.refreshExpirationMs = refreshExpirationMs;
    }

    public String generateAccessToken(Credentials credentials) {
        return buildToken(credentials, "access", accessExpirationMs);
    }

    public String generateRefreshToken(Credentials credentials) {
        return buildToken(credentials, "refresh", refreshExpirationMs);
    }

    public Claims parse(String token) {
        return Jwts.parser()
                .verifyWith(keys.getPublicKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private String buildToken(Credentials credentials, String type, long expirationMs) {
        Date now = new Date();
        return Jwts.builder()
                .header().keyId(keys.getKeyId()).and()
                .subject(credentials.getLogin())
                .claim("userId", credentials.getUserId())
                .claim("role", credentials.getRole())
                .claim("type", type)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + expirationMs))
                .signWith(keys.getPrivateKey(), Jwts.SIG.RS256)
                .compact();
    }
}