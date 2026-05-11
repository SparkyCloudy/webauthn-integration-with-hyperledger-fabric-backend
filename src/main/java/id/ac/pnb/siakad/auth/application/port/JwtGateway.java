package id.ac.pnb.siakad.auth.application.port;

import java.util.Map;

public interface JwtGateway {
  String generateAccessToken(String username);

  String generateAccessToken(Map<String, Object> extraClaims, String userId);

  String generateRefreshToken(String userId);

  String extractUsername(String token);

  boolean isTokenValid(String token);
}
