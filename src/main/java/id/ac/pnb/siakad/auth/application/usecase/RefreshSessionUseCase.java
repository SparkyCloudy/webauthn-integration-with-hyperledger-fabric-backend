package id.ac.pnb.siakad.auth.application.usecase;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import id.ac.pnb.siakad.auth.application.port.JwtGateway;
import id.ac.pnb.siakad.fabric.application.port.FabricWalletQueryGateway;
import id.ac.pnb.siakad.shared.application.UseCase;
import id.ac.pnb.siakad.shared.application.exception.UnauthorizedException;
import id.ac.pnb.siakad.shared.application.port.LoggerGateway;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@UseCase
public class RefreshSessionUseCase {

  private final LoggerGateway log;
  private final JwtGateway jwtGateway;
  private final FabricWalletQueryGateway fabricWalletQueryGateway;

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
    
    boolean isEnrollmentCompleted = fabricWalletQueryGateway.findWalletByUserId(UUID.fromString(userId)).isPresent();
    claims.put("is_enrollment_completed", isEnrollmentCompleted);

    String newAccessToken = jwtGateway.generateAccessToken(claims, userId);
    log.info("Successfully generated new access token for user ID: {}", userId);

    return newAccessToken;
  }
}
