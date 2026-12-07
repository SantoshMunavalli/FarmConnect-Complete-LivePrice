package com.farmconnect.security;

import com.farmconnect.entity.User;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Date;

@Component
public class JwtTokenProvider {
    @Value("${app.jwt.secret}") private String secret;
    @Value("${app.jwt.expiration-ms:86400000}") private long expirationMs;
    private SecretKey key;
    @PostConstruct void init() {
        if(secret == null || secret.isBlank()) throw new IllegalStateException(
            "Set JWT_SECRET to a Base64-encoded random secret of at least 32 bytes.");
        byte[] bytes=Base64.getDecoder().decode(secret);
        if(bytes.length < 32) throw new IllegalStateException("JWT_SECRET must decode to at least 32 bytes.");
        key=Keys.hmacShaKeyFor(bytes);
    }
    public String createToken(User user) {
        Date now=new Date();
        return Jwts.builder().subject(user.getMobile()).claim("role",user.getRole().name())
          .issuedAt(now).expiration(new Date(now.getTime()+expirationMs)).signWith(key).compact();
    }
    public String getMobile(String token) {
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload().getSubject();
    }
}