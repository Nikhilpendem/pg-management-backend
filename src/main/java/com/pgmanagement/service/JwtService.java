package com.pgmanagement.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;

import java.util.Date;
import java.util.function.Function;

@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String secretKey;

    @Value("${jwt.access-expiration}")
    private long accessExpiration;

    @Value("${jwt.refresh-expiration}")
    private long refreshExpiration;

    public String generateAccessToken(
            UserDetails userDetails) {

        return generateToken(
                userDetails,
                accessExpiration,
                "ACCESS");
    }

    public String generateRefreshToken(
            UserDetails userDetails) {

        return generateToken(
                userDetails,
                refreshExpiration,
                "REFRESH");
    }

    private String generateToken(
            UserDetails userDetails,
            long expiration,
            String tokenType) {

        return Jwts.builder()

                // Owner ID is stored here
                .subject(userDetails.getUsername())

                .claim("tokenType", tokenType)

                .issuedAt(new Date())

                .expiration(
                        new Date(
                                System.currentTimeMillis()
                                        + expiration))

                .signWith(getSigningKey())

                .compact();
    }

    public String extractUsername(
            String token) {

        return extractClaim(
                token,
                Claims::getSubject);
    }

    public String extractTokenType(
            String token) {

        return extractClaim(
                token,
                claims -> claims.get(
                        "tokenType",
                        String.class));
    }

    public boolean isAccessToken(
            String token) {

        try {

            return "ACCESS".equals(
                    extractTokenType(token));

        } catch (Exception exception) {

            return false;
        }
    }

    public boolean isRefreshToken(
            String token) {

        try {

            return "REFRESH".equals(
                    extractTokenType(token));

        } catch (Exception exception) {

            return false;
        }
    }

    public boolean isTokenValid(
            String token,
            UserDetails userDetails) {

        try {

            String username = extractUsername(token);

            return username != null
                    && username.equals(
                            userDetails.getUsername())
                    && !isTokenExpired(token);

        } catch (Exception exception) {

            return false;
        }
    }

    private boolean isTokenExpired(
            String token) {

        return extractExpiration(token)
                .before(new Date());
    }

    private Date extractExpiration(
            String token) {

        return extractClaim(
                token,
                Claims::getExpiration);
    }

    private <T> T extractClaim(
            String token,
            Function<Claims, T> resolver) {

        Claims claims = Jwts.parser()

                .verifyWith(getSigningKey())

                .build()

                .parseSignedClaims(token)

                .getPayload();

        return resolver.apply(claims);
    }

    private SecretKey getSigningKey() {

        byte[] keyBytes = Decoders.BASE64.decode(secretKey);

        return Keys.hmacShaKeyFor(keyBytes);
    }
}