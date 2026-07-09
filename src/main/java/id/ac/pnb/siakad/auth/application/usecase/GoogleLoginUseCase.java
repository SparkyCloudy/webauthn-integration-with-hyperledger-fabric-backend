package id.ac.pnb.siakad.auth.application.usecase;

import java.util.HashMap;
import java.util.Map;

import id.ac.pnb.siakad.auth.api.dto.GoogleLoginRequest;
import id.ac.pnb.siakad.auth.application.dto.AuthTokens;
import id.ac.pnb.siakad.auth.application.dto.GoogleProfile;
import id.ac.pnb.siakad.auth.application.port.AuthUserGateway;
import id.ac.pnb.siakad.auth.application.port.GoogleTokenGateway;
import id.ac.pnb.siakad.auth.application.port.JwtGateway;
import id.ac.pnb.siakad.fabric.application.port.FabricWalletQueryGateway;
import id.ac.pnb.siakad.shared.application.UseCase;
import id.ac.pnb.siakad.shared.application.exception.ForbiddenException;
import id.ac.pnb.siakad.shared.application.port.LoggerGateway;
import id.ac.pnb.siakad.user.application.dto.UserProfile;
import id.ac.pnb.siakad.user.application.port.UserQueryGateway;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@UseCase
public class GoogleLoginUseCase {

  private final LoggerGateway log;
  private final GoogleTokenGateway googleTokenGateway;
  private final UserQueryGateway userQueryGateway;
  private final JwtGateway jwtGateway;
  private final FabricWalletQueryGateway fabricWalletQueryGateway;
  private final AuthUserGateway authUserGateway;

  public AuthTokens execute(GoogleLoginRequest request) {
    log.info("Executing Google Login Use Case");

    GoogleProfile profile = googleTokenGateway.verifyToken(request.getIdToken());
    UserProfile userProfile = userQueryGateway.findByEmail(profile.email())
        .orElseThrow(() -> new ForbiddenException("User with email " +
            profile.email() + " is not registered"));

    // Sync displayName and picture to the database
    authUserGateway.updateProfile(userProfile.id(), profile.displayName(), profile.picture());

    // Create an updated user profile representing the saved state
    UserProfile updatedUserProfile = new UserProfile(
        userProfile.id(),
        userProfile.email(),
        profile.displayName(),
        profile.picture(),
        userProfile.role()
    );

    Map<String, Object> claims = createClaims(updatedUserProfile);
    String accessToken = jwtGateway.generateAccessToken(claims, updatedUserProfile.id().toString());
    String refreshToken = jwtGateway.generateRefreshToken(claims, updatedUserProfile.id().toString());

    log.info("Google Login successful for email: {}", updatedUserProfile.email());

    return new AuthTokens(accessToken, refreshToken);
  }

  private Map<String, Object> createClaims(UserProfile profile) {
    Map<String, Object> claims = new HashMap<>();

    claims.put("email", profile.email());
    claims.put("display_name", profile.displayName());
    claims.put("picture", profile.picture());
    claims.put("role", profile.role());

    boolean isEnrollmentCompleted = fabricWalletQueryGateway.findWalletByUserId(profile.id()).isPresent();
    claims.put("is_enrollment_completed", isEnrollmentCompleted);

    return claims;
  }
}
