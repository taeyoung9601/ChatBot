package com.example.login.util;



import com.example.login.dto.TokenDTO;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

public class JwtUtil {
    static String key = "Nf79LrqFtKqgkmv_7K7fFi2LZC8Hogd2DpqZcKqdugxOqA62wsODU-4cZ4zFb5Wj";
    static SecretKey secretKey = Keys.hmacShaKeyFor(key.getBytes(StandardCharsets.UTF_8));
    private static final String ISSUER = "your-app-name";
    private static final String AUDIENCE = "your-app-client";

    public static String generateToken(TokenDTO dto) {
        long now = System.currentTimeMillis();
        long exp = now + 1000 * 60 * 60; // 1시간

        return Jwts.builder()
                .setSubject(dto.getSub())
                .setIssuedAt(new Date(now))
                .setExpiration(new Date(exp))
                .setIssuer(ISSUER)
                .setAudience(AUDIENCE)
                .claim("user_name", dto.getUserName())
//                .claim("role", dto.getRole())
                .signWith(secretKey, SignatureAlgorithm.HS256)
                .compact();
    }

    public static String getUserIdFromToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(secretKey)
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    public static boolean validateToken(String token) {
        try {
            getUserIdFromToken(token);
            return true;
        } catch (JwtException e) {
            return false;
        }
    }
}
