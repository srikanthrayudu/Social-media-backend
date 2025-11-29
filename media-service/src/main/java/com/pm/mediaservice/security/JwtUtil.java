package com.pm.mediaservice.security;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import javax.crypto.SecretKey;

import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;

import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.SignatureAlgorithm;

@Component
public class JwtUtil {

  private final SecretKey key;
  private final long expirationMs;

  // Constructor initializes the signing key from application properties
  public JwtUtil(@Value("${auth.jwt.secret}") String secret,
                 @Value("${auth.jwt.expiration-ms:3600000}") long expirationMs) {
    this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    this.expirationMs = expirationMs;
  }

  /**
   * Generate a JWT token with subject (username) and custom uid claim.
   */
  public String generateToken(String username, Long userId) {
    Date now = new Date();
    Date expiryDate = new Date(now.getTime() + expirationMs);

    return Jwts.builder()
        .setSubject(username)
        .claim("uid", userId)
        .setIssuedAt(now)
        .setExpiration(expiryDate)
        .signWith(key, SignatureAlgorithm.HS256)
        .compact();
  }

  /**
   * Extracts the user ID (uid claim) from the JWT token.
   */
  public Long getUserId(String token) throws JwtException {
    Jws<Claims> jws = Jwts.parser()
        .verifyWith(key)
        .build()
        .parseSignedClaims(token);
    return jws.getPayload().get("uid", Long.class);
  }

  /**
   * Validates the token and returns the username (subject).
   */
  public String validateAndGetUsername(String token) throws JwtException {
    Jws<Claims> jws = Jwts.parser()
        .verifyWith(key)
        .build()
        .parseSignedClaims(token);
    return jws.getPayload().getSubject();
  }

  /**
   * Check if token is expired.
   */
  public boolean isTokenExpired(String token) {
    try {
      Date expiration = Jwts.parser()
          .verifyWith(key)
          .build()
          .parseSignedClaims(token)
          .getPayload()
          .getExpiration();
      return expiration.before(new Date());
    } catch (JwtException e) {
      return true; // invalid token treated as expired
    }
  }
}
