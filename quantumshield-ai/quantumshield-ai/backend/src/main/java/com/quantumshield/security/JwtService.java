package com.quantumshield.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

@Service
public class JwtService {

    private final SecretKey key;
    private final long accessTtlMs;

    public JwtService(
            @Value("${quantumshield.jwt.secret}") String secret,
            @Value("${quantumshield.jwt.access-token-ttl-minutes}") long accessTtlMinutes) {
        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        this.accessTtlMs = accessTtlMinutes * 60_000;
    }

    public String generateToken(String username, Long userId, List<String> roles) {
        Date now = new Date();
        return Jwts.builder()
                .subject(username)
                .claim("uid", userId)
                .claim("roles", roles)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + accessTtlMs))
                .signWith(key)
                .compact();
    }

    public long getAccessTtlSeconds() { return accessTtlMs / 1000; }

    public String extractUsername(String token) {
        return parse(token, Claims::getSubject);
    }

    public boolean isValid(String token, String expectedUsername) {
        try {
            final Claims c = allClaims(token);
            return c.getSubject().equals(expectedUsername) && c.getExpiration().after(new Date());
        } catch (Exception e) {
            return false;
        }
    }

    @SuppressWarnings("unchecked")
    public List<String> extractRoles(String token) {
        Object roles = allClaims(token).get("roles");
        return roles instanceof List<?> l ? (List<String>) l : List.of();
    }

    private <T> T parse(String token, Function<Claims, T> resolver) {
        return resolver.apply(allClaims(token));
    }

    private Claims allClaims(String token) {
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }
}
