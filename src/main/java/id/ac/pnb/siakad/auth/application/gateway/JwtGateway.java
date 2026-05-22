package id.ac.pnb.siakad.auth.application.gateway;

import java.util.Map;

public interface JwtGateway {
  String generateAccessToken(String username);

  String generateAccessToken(Map<String, Object> extraClaims, String userId);

  String generateRefreshToken(String userId);

  String generateRefreshToken(Map<String, Object> extraClaims, String userId);

  String extractUserId(String token);

  Map<String, Object> extractClaims(String token);

  boolean isTokenValid(String token);
}
