package com.example.restaurant.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Service
public class JwtService {

    // 🔑 Şifreleme için gizli bir anahtar (Secret Key) üretiyoruz.
    // Gerçek projelerde bu güvenli bir yerden okunur ama test için böyle sabit üretebiliriz.
    private final Key SECRET_KEY = Keys.secretKeyFor(SignatureAlgorithm.HS256);

    // 🎫 1. Kullanıcı Giriş Yaptığında Ona Token (Dijital Bilet) Üreten Metot
    public String generateToken(String email) {
        Map<String, Object> claims = new HashMap<>();
        return createToken(claims, email);
    }

    private String createToken(Map<String, Object> claims, String subject) {
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject) // Biletin sahibinin emaili
                .setIssuedAt(new Date(System.currentTimeMillis())) // Biletin basılma zamanı
                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 10)) // 10 saat geçerli bilet
                .signWith(SECRET_KEY, SignatureAlgorithm.HS256) // Dijital imzamız
                .compact();
    }

    // 🧐 2. Gelen Biletin İçinden Kullanıcı Emailini Okuyan Metot
    public String extractEmail(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    // ⏳ 3. Gelen Biletin Süresi Dolmuş mu Diye Kontrol Eden Metot
    public boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    // 📑 4. Bilet Doğru mu ve Bu Kullanıcıya mı Ait Kontrolü
    public boolean validateToken(String token, String email) {
        final String extractedEmail = extractEmail(token);
        return (extractedEmail.equals(email) && !isTokenExpired(token));
    }

    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(SECRET_KEY)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}