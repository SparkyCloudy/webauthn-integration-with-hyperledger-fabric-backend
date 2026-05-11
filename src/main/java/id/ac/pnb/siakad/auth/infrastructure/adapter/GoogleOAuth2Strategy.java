package id.ac.pnb.siakad.auth.infrastructure.adapter;

import java.util.HashMap;

import org.springframework.stereotype.Service;

import id.ac.pnb.siakad.auth.application.command.GoogleOAuth2Command;
import id.ac.pnb.siakad.auth.application.port.AuthUserRepositoryPort;
import id.ac.pnb.siakad.auth.application.port.AuthenticationStrategy;
import id.ac.pnb.siakad.auth.application.port.GoogleTokenGateway;
import id.ac.pnb.siakad.auth.application.port.JwtGateway;
import id.ac.pnb.siakad.auth.domain.AuthTokens;
import id.ac.pnb.siakad.auth.domain.AuthenticationResult;
import id.ac.pnb.siakad.auth.domain.GoogleProfile;
import id.ac.pnb.siakad.auth.domain.UserProfile;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
@Slf4j
public class GoogleOAuth2Strategy implements AuthenticationStrategy<GoogleOAuth2Command> {

  private final GoogleTokenGateway googleTokenGateway;
  private final AuthUserRepositoryPort authUserRepositoryPort;
  private final JwtGateway jwtGateway;
  private final ObjectMapper objectMapper;

  @Override
  public AuthenticationResult authenticate(GoogleOAuth2Command command) {
    log.info("Executing Google Login Use Case");

    GoogleProfile profile = googleTokenGateway.verifyToken(command.idToken());
    UserProfile userProfile = authUserRepositoryPort.ensureUserExists(profile.email(), profile.displayName(),
        profile.picture());
    var claims = objectMapper.convertValue(userProfile,
        new TypeReference<HashMap<String, Object>>() {
        });

    String accessToken = jwtGateway.generateAccessToken(claims, userProfile.id().toString());
    String refreshToken = jwtGateway.generateRefreshToken(userProfile.id().toString());
    var result = AuthenticationResult.success(new AuthTokens(accessToken, refreshToken));

    log.info("Google Login successful for email: {}", userProfile.email());

    return result;
  }
}
