package id.ac.pnb.siakad.auth.api;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import id.ac.pnb.siakad.auth.api.dto.AuthResponse;
import id.ac.pnb.siakad.auth.api.dto.GoogleLoginRequest;
import id.ac.pnb.siakad.auth.application.AuthenticateUseCase;
import id.ac.pnb.siakad.auth.application.command.GoogleOAuth2Command;
import id.ac.pnb.siakad.auth.domain.AuthenticationResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

  private final AuthenticateUseCase authenticateUseCase;

  @Value("${jwt.refresh.expiration:604800000}")
  private long refreshTokenExpirationMs;

  @PostMapping("/google")
  public ResponseEntity<?> authenticateWithGoogle(@RequestBody GoogleLoginRequest request) {
    log.info("Received Google login request");
    try {
      var result = authenticateUseCase.execute(new GoogleOAuth2Command(request.getIdToken()));

      switch (result) {
        case AuthenticationResult.Success successResult -> {
          String refreshToken = successResult.tokens().refresh();
          String accessToken = successResult.tokens().access();

          ResponseCookie refreshCookie = ResponseCookie.from("refresh_token", refreshToken)
              .httpOnly(true)
              .secure(true) // Should be true in production (HTTPS)
              .path("/api/auth/refresh") // Restrict cookie to the refresh endpoint
              .maxAge(Duration.ofSeconds(refreshTokenExpirationMs / 1000)) // maxAge is in seconds
              .sameSite("Lax")
              .build();

          return ResponseEntity.ok()
              .header(HttpHeaders.SET_COOKIE, refreshCookie.toString())
              .body(new AuthResponse(accessToken));
        }
        case AuthenticationResult.Failure failureResult -> {
          return ResponseEntity.badRequest().body("Authentication failed: " + failureResult.reason());
        }
        default -> {
          log.error("Unknown authentication result type: {}", result.getClass().getName());
          return ResponseEntity.internalServerError().body("Unknown authentication result");
        }
      }
    } catch (IllegalArgumentException e) {
      log.error("Authentication failed: {}", e.getMessage());
      return ResponseEntity.badRequest().body("Authentication failed: " + e.getMessage());
    } catch (Exception e) {
      log.error("Internal server error during authentication", e);
      return ResponseEntity.internalServerError().body("Internal server error");
    }
  }
}
