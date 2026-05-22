package id.ac.pnb.siakad.auth.application;

import java.util.HashMap;
import java.util.Map;

import id.ac.pnb.siakad.auth.api.dto.GoogleLoginRequest;
import id.ac.pnb.siakad.auth.application.gateway.GoogleTokenGateway;
import id.ac.pnb.siakad.auth.application.gateway.JwtGateway;
import id.ac.pnb.siakad.auth.domain.AuthTokens;
import id.ac.pnb.siakad.auth.domain.GoogleProfile;
import id.ac.pnb.siakad.shared.application.exception.ForbiddenException;
import id.ac.pnb.siakad.shared.application.gateway.LoggerGateway;
import id.ac.pnb.siakad.user.application.dto.UserProfile;
import id.ac.pnb.siakad.user.application.port.UserQueryGateway;
import id.ac.pnb.siakad.user.domain.UserEmail;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class GoogleLoginUseCase {

  private final LoggerGateway log;
  private final GoogleTokenGateway googleTokenGateway;
  private final UserQueryGateway userQueryGateway;
  private final JwtGateway jwtGateway;

  public AuthTokens execute(GoogleLoginRequest request) {
    log.info("Executing Google Login Use Case");

    GoogleProfile profile = googleTokenGateway.verifyToken(request.getIdToken());
    UserProfile userProfile = userQueryGateway.findByEmail(new UserEmail(profile.email()))
        .orElseThrow(() -> new ForbiddenException("User with email " +
            profile.email() + " is not registered"));

    Map<String, Object> claims = createClaims(userProfile);
    String accessToken = jwtGateway.generateAccessToken(claims, userProfile.id().toString());
    String refreshToken = jwtGateway.generateRefreshToken(claims, userProfile.id().toString());

    log.info("Google Login successful for email: {}", userProfile.email());

    return new AuthTokens(accessToken, refreshToken);
  }

  private Map<String, Object> createClaims(UserProfile profile) {
    Map<String, Object> claims = new HashMap<>();

    claims.put("email", profile.email());
    claims.put("display_name", profile.displayName());
    claims.put("picture", profile.picture());
    claims.put("role", profile.role());

    return claims;
  }
}

