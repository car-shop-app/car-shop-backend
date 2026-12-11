//package com.packt.CarDatabase.service;
//
//import io.jsonwebtoken.Claims;
//import io.jsonwebtoken.Jwts;
//import io.jsonwebtoken.security.Keys;
//
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.stereotype.Service;
//
//import javax.crypto.SecretKey;
//import java.nio.charset.StandardCharsets;
//import java.util.Date;
//
//@Service
//public class JwtService {
//
//    private static final long ACCESS_TOKEN_EXPIRATION = 15 * 60 * 1000; // 15 minutes
//    private final SecretKey secretKey;
//
//    public JwtService(@Value("${jwt.secret}") String jwtSecret) {
//        this.secretKey = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
//    }
//
//    public String generateAccessToken(String username) {
//        return Jwts.builder()
//                .setSubject(username)
//                .setExpiration(new Date(System.currentTimeMillis() + ACCESS_TOKEN_EXPIRATION))
//                .signWith(secretKey)
//                .compact();
//    }
//
//    public String extractUsername(String token) {
//
//        Claims claims =
//                Jwts.parserBuilder()
//                        .setSigningKey(secretKey)
//                        .build()
//                        .parseClaimsJws(token)
//                        .getBody();
//
//        return claims.getSubject();
//    }
//
//    public boolean isValid(String token) {
//
//        try {
//
//            Jwts.parserBuilder()
//                    .setSigningKey(secretKey)
//                    .build()
//                    .parseClaimsJws(token);
//
//            return true;
//
//        } catch (Exception ex) {
//
//            return false;
//        }
//    }
//}

package com.packt.CarDatabase.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class JwtService {

    private static final long ACCESS_TOKEN_EXPIRATION = 15 * 60 * 1000; // 15 minutes
    private static final String AUTHORITIES_CLAIM = "authorities";
    private final SecretKey secretKey;

    public JwtService(@Value("${jwt.secret}") String jwtSecret) {
        this.secretKey = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
    }

    public String generateAccessToken(
            String username,
            Collection<? extends GrantedAuthority> authorities) {

        long now = System.currentTimeMillis();
        return Jwts.builder()
                .setSubject(username)
                .claim(AUTHORITIES_CLAIM,
                        authorities.stream().map(GrantedAuthority::getAuthority).toList())
                .setIssuedAt(new Date(now))
                .setExpiration(new Date(now + ACCESS_TOKEN_EXPIRATION))
                .signWith(secretKey)
                .compact();
    }

    /**
     * Verifies signature and expiry. Empty when the token is invalid or expired.
     */
    public Optional<Claims> parse(String token) {
        try {
            return Optional.of(
                    Jwts.parserBuilder()
                            .setSigningKey(secretKey)
                            .build()
                            .parseClaimsJws(token)
                            .getBody());
        } catch (JwtException | IllegalArgumentException ex) {
            return Optional.empty();
        }
    }

    public List<GrantedAuthority> extractAuthorities(Claims claims) {
        Object raw = claims.get(AUTHORITIES_CLAIM);
        if (!(raw instanceof List<?> list)) {
            return List.of();
        }
        return list.stream()
                .<GrantedAuthority>map(a -> new SimpleGrantedAuthority(String.valueOf(a)))
                .toList();
    }
}