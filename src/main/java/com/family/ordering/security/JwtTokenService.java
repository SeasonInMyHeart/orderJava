package com.family.ordering.security;

import com.family.ordering.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Component;

@Component
public class JwtTokenService {

    private final JwtProperties jwtProperties;
    private final SecretKey signingKey;

    public JwtTokenService(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
        this.signingKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtProperties.getSecret()));
    }

    public String generateToken(UserPrincipal userPrincipal) {
        long now = System.currentTimeMillis();
        long expireAt = now + jwtProperties.getAccessTokenExpire();
        return Jwts.builder()
                .subject(userPrincipal.getUsername())
                .issuer(jwtProperties.getIssuer())
                .claim("uid", userPrincipal.getUser().getId())
                .claim("role", userPrincipal.getUser().getRole())
                .issuedAt(new Date(now))
                .expiration(new Date(expireAt))
                .signWith(signingKey)
                .compact();
    }

    public String extractUsername(String token) {
        return parseClaims(token).getSubject();
    }

    public boolean isTokenValid(String token, UserPrincipal userPrincipal) {
        String username = extractUsername(token);
        return username.equals(userPrincipal.getUsername()) && !isTokenExpired(token);
    }

    public boolean isTokenExpired(String token) {
        return parseClaims(token).getExpiration().before(new Date());
    }

    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
