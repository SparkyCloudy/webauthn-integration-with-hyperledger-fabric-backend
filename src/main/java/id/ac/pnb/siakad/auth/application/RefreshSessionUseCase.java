package id.ac.pnb.siakad.auth.application;

import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;

import id.ac.pnb.siakad.auth.application.gateway.JwtGateway;
import id.ac.pnb.siakad.shared.application.exception.UnauthorizedException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class RefreshSessionUseCase {

  private final JwtGateway jwtGateway;

  public String execute(String refreshToken) {
    log.info("Executing Refresh Session Use Case");

    if (refreshToken == null || refreshToken.isBlank()) {
      throw new UnauthorizedException("Refresh token is missing");
    }

    if (!jwtGateway.isTokenValid(refreshToken)) {
      throw new UnauthorizedException("Invalid or expired refresh token");
    }

    String userId = jwtGateway.extractUserId(refreshToken);
    if (userId == null) {
      throw new UnauthorizedException("Invalid refresh token: missing user identifier");
    }

    Map<String, Object> claims = new HashMap<>(jwtGateway.extractClaims(refreshToken));
    claims.remove("sub");
    claims.remove("exp");
    claims.remove("iat");
    claims.remove("nbf");
    claims.remove("jti");

    String newAccessToken = jwtGateway.generateAccessToken(claims, userId);
    log.info("Successfully generated new access token for user ID: {}", userId);

    return newAccessToken;
  }
}
