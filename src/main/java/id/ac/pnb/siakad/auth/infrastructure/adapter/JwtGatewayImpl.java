package id.ac.pnb.siakad.auth.infrastructure.adapter;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

import id.ac.pnb.siakad.auth.application.port.JwtGateway;
import id.ac.pnb.siakad.shared.application.port.LoggerGateway;
import id.ac.pnb.siakad.shared.infrastructure.properties.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;

@Component
public class JwtGatewayImpl implements JwtGateway {

  private final LoggerGateway log;
  private final JwtProperties jwtProperties;
  private final ResourceLoader resourceLoader;
  private final PrivateKey privateKey;
  private final PublicKey publicKey;

  public JwtGatewayImpl(final JwtProperties jwtProperties, final ResourceLoader resourceLoader,
      final LoggerGateway log) {
    this.jwtProperties = jwtProperties;
    this.resourceLoader = resourceLoader;
    this.log = log;
    try {
      KeyMaterial keyMaterial = loadKeyMaterial(jwtProperties, resourceLoader);
      this.privateKey = keyMaterial.privateKey();
      this.publicKey = keyMaterial.publicKey();
    } catch (IllegalStateException e) {
      log.error("JWT key configuration error: {}", e.getMessage());
      throw e;
    } catch (IOException | IllegalArgumentException | GeneralSecurityException e) {
      log.error("Failed to load RSA keys from configured sources.", e);
      throw new IllegalStateException("Failed to load RSA keys", e);
    }
  }

  private static KeyMaterial loadKeyMaterial(JwtProperties jwtProperties, ResourceLoader resourceLoader)
      throws IOException, GeneralSecurityException {
    String privateKeyPath = requireConfigured(jwtProperties.getPrivateKeyPath(), "jwt.private-key-path");
    String publicKeyPath = requireConfigured(jwtProperties.getPublicKeyPath(), "jwt.public-key-path");

    PrivateKey privateKey = loadPrivateKey(privateKeyPath, resourceLoader);
    PublicKey publicKey = loadPublicKey(publicKeyPath, resourceLoader);
    return new KeyMaterial(privateKey, publicKey);
  }

  private static PrivateKey loadPrivateKey(String location, ResourceLoader resourceLoader)
      throws IOException, GeneralSecurityException {
    String pem = readPem(location, resourceLoader);
    byte[] privateKeyBytes = decodePem(pem, "PRIVATE KEY");
    if (privateKeyBytes == null && pem.contains("BEGIN RSA PRIVATE KEY")) {
      throw new IllegalStateException(
          "Unsupported private key format in " + location + ". Convert PKCS#1 to PKCS#8.");
    }
    if (privateKeyBytes == null) {
      throw new IllegalStateException(
          "Unsupported private key format in " + location + ". Expected PEM 'BEGIN PRIVATE KEY'.");
    }

    PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(privateKeyBytes);
    return KeyFactory.getInstance("RSA").generatePrivate(keySpec);
  }

  private static PublicKey loadPublicKey(String location, ResourceLoader resourceLoader)
      throws IOException, GeneralSecurityException {
    String pem = readPem(location, resourceLoader);
    byte[] publicKeyBytes = decodePem(pem, "PUBLIC KEY");
    if (publicKeyBytes != null) {
      X509EncodedKeySpec keySpec = new X509EncodedKeySpec(publicKeyBytes);
      return KeyFactory.getInstance("RSA").generatePublic(keySpec);
    }

    byte[] certificateBytes = decodePem(pem, "CERTIFICATE");
    if (certificateBytes != null) {
      CertificateFactory factory = CertificateFactory.getInstance("X.509");
      X509Certificate certificate = (X509Certificate) factory
          .generateCertificate(new ByteArrayInputStream(certificateBytes));
      return certificate.getPublicKey();
    }

    throw new IllegalStateException(
        "Unsupported public key format in " + location
            + ". Expected PEM 'BEGIN PUBLIC KEY' or 'BEGIN CERTIFICATE'.");
  }

  private static String readPem(String location, ResourceLoader resourceLoader) throws IOException {
    Resource resource = resourceLoader.getResource(location);
    if (!resource.exists()) {
      throw new IllegalStateException("JWT key resource not found: " + location + ".");
    }

    try (InputStream inputStream = resource.getInputStream()) {
      return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
    }
  }

  private static byte[] decodePem(String pem, String type) {
    String begin = "-----BEGIN " + type + "-----";
    String end = "-----END " + type + "-----";
    int beginIndex = pem.indexOf(begin);
    if (beginIndex < 0) {
      return null;
    }
    int endIndex = pem.indexOf(end);
    if (endIndex < 0) {
      throw new IllegalStateException("Missing PEM footer for " + type + ".");
    }
    String base64 = pem.substring(beginIndex + begin.length(), endIndex)
        .replaceAll("\\s", "");
    if (base64.isBlank()) {
      throw new IllegalStateException("PEM payload is empty for " + type + ".");
    }
    return Base64.getDecoder().decode(base64);
  }

  private static boolean isConfigured(String value) {
    return value != null && !value.isBlank();
  }

  private static String requireConfigured(String value, String propertyName) {
    if (isConfigured(value)) {
      return value;
    }

    throw new IllegalStateException("JWT property is required: " + propertyName + ".");
  }

  private record KeyMaterial(PrivateKey privateKey, PublicKey publicKey) {
  }

  @Override
  public String generateAccessToken(String username) {
    return buildToken(new HashMap<>(), username, this.jwtProperties.getAccessTokenExpiration().toMillis());
  }

  @Override
  public String generateAccessToken(Map<String, Object> extraClaims, String userId) {
    return buildToken(extraClaims, userId, this.jwtProperties.getAccessTokenExpiration().toMillis());
  }

  @Override
  public String generateRefreshToken(String userId) {
    return buildToken(new HashMap<>(), userId, this.jwtProperties.getRefreshTokenExpiration().toMillis());
  }

  @Override
  public String generateRefreshToken(Map<String, Object> extraClaims, String userId) {
    return buildToken(extraClaims, userId, this.jwtProperties.getRefreshTokenExpiration().toMillis());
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
  public String extractUserId(String token) {
    return extractAllClaims(token).getSubject();
  }

  @Override
  public Map<String, Object> extractClaims(String token) {
    return new HashMap<>(extractAllClaims(token));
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
