package com.itk.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.function.Function;

@Component
public class JWTUtils {

    // Ключ шифрования для JWT
    private final SecretKey secretKey;

    private static final long ACCESS_TOKEN_EXPIRATION = 60*60*1000;

    private static final long REFRESH_TOKEN_EXPIRATION = 24 * 60 * 60 * 1000;

    public JWTUtils(){
        // Строка, используемая для создания секретного ключа
        String secreteString = "8432544326D635166546A576E5A72347537782141254432A462D4A614E645267";
        byte[] keyBytes = Decoders.BASE64.decode(secreteString);
        this.secretKey = Keys.hmacShaKeyFor(keyBytes);
    }

    /* Метод для генерации JWT токена на основе данных пользователя */
    public String generateToken(UserDetails userDetails){
        return Jwts.builder()
                .claim("type", "ACCESS")
                .subject(userDetails.getUsername())
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + ACCESS_TOKEN_EXPIRATION))
                .signWith(secretKey)
                .compact();
    }

    /* Метод для генерации токена обновления (refresh token) */
    public String generateRefreshToken(HashMap<String, Object> claims, UserDetails userDetails) {
        claims.put("type", "REFRESH");
        return Jwts.builder()
                .claims(claims)
                .subject(userDetails.getUsername())
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + REFRESH_TOKEN_EXPIRATION))
                .signWith(secretKey)
                .compact();
    }


    public String extractUsername(String token) {
        return extractClaims(token, Claims::getSubject);
    }

    // Метод для извлечения имени пользователя из токена
    private <T> T extractClaims(String token, Function<Claims, T> claimsTFunction) {
        return claimsTFunction.apply(
                Jwts.parser()
                        .verifyWith(secretKey)
                        .build()
                        .parseSignedClaims(token)
                        .getPayload()
        );
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername())  && !isTokenExpired(token));
    }

    private boolean isTokenExpired(String token) {
        return extractClaims(token, Claims::getExpiration).before(new Date());
    }

}

