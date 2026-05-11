package id.ac.pnb.siakad.auth.infrastructure.adapter;

import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import id.ac.pnb.siakad.auth.application.port.JwtGateway;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class JwtAdapter implements JwtGateway {

  private final PrivateKey privateKey;
  private final PublicKey publicKey;
  private final long accessTokenExpirationMs;
  private final long refreshTokenExpirationMs;

  public JwtAdapter(
      @Value("${jwt.private.key:}") String privateKeyStr,
      @Value("${jwt.public.key:}") String publicKeyStr,
      @Value("${jwt.access.expiration:900000}") long accessTokenExpirationMs, // default 15 min
      @Value("${jwt.refresh.expiration:604800000}") long refreshTokenExpirationMs) { // default 7 days
    this.accessTokenExpirationMs = accessTokenExpirationMs;
    this.refreshTokenExpirationMs = refreshTokenExpirationMs;

    if (privateKeyStr != null && !privateKeyStr.isBlank() && publicKeyStr != null && !publicKeyStr.isBlank()) {
      try {
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        byte[] privateKeyBytes = Base64.getDecoder().decode(privateKeyStr);
        this.privateKey = keyFactory.generatePrivate(new PKCS8EncodedKeySpec(privateKeyBytes));

        byte[] publicKeyBytes = Base64.getDecoder().decode(publicKeyStr);
        this.publicKey = keyFactory.generatePublic(new X509EncodedKeySpec(publicKeyBytes));
      } catch (Exception e) {
        log.error("Failed to load RSA keys from properties. Ensure they are Base64 encoded.", e);
        throw new RuntimeException("Failed to load RSA keys", e);
      }
    } else {
      log.warn("JWT RSA keys not provided in properties. Generating temporary keys for this session.");
      KeyPair keyPair = Jwts.SIG.RS256.keyPair().build();
      this.privateKey = keyPair.getPrivate();
      this.publicKey = keyPair.getPublic();
    }
  }

  @Override
  public String generateAccessToken(String username) {
    return buildToken(new HashMap<>(), username, accessTokenExpirationMs);
  }

  @Override
  public String generateAccessToken(Map<String, Object> extraClaims, String userId) {
    return buildToken(extraClaims, userId, accessTokenExpirationMs);
  }

  @Override
  public String generateRefreshToken(String userId) {
    return buildToken(new HashMap<>(), userId, refreshTokenExpirationMs);
  }

  private String buildToken(Map<String, Object> extraClaims, String userId, long expiration) {
    return Jwts.builder()
        .claims(extraClaims)
        .subject(userId)
        .issuedAt(new Date(System.currentTimeMillis()))
        .expiration(new Date(System.currentTimeMillis() + expiration))
        .signWith(privateKey, Jwts.SIG.RS256)
        .compact();
  }

  @Override
  public String extractUsername(String token) {
    return extractAllClaims(token).getSubject();
  }

  @Override
  public boolean isTokenValid(String token) {
    try {
      return !extractAllClaims(token).getExpiration().before(new Date());
    } catch (Exception e) {
      log.error("JWT validation failed: {}", e.getMessage());
      return false;
    }
  }

  private Claims extractAllClaims(String token) {
    return Jwts.parser()
        .verifyWith(publicKey)
        .build()
        .parseSignedClaims(token)
        .getPayload();
  }
}
