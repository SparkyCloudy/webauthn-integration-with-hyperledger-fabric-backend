package id.ac.pnb.siakad.auth.api;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import id.ac.pnb.siakad.auth.api.dto.AuthResponse;
import id.ac.pnb.siakad.auth.api.dto.GoogleLoginRequest;
import id.ac.pnb.siakad.auth.application.dto.AuthTokens;
import id.ac.pnb.siakad.auth.application.usecase.GoogleLoginUseCase;
import id.ac.pnb.siakad.auth.application.usecase.RefreshSessionUseCase;
import id.ac.pnb.siakad.shared.application.port.LoggerGateway;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Validated
public class AuthController {

  private final LoggerGateway log;
  private final GoogleLoginUseCase googleLoginUseCase;
  private final RefreshSessionUseCase refreshSessionUseCase;

  @Value("${jwt.refresh.expiration:604800000}")
  private long refreshTokenExpirationMs;

  @PostMapping("/google")
  public ResponseEntity<AuthResponse> authenticateWithGoogle(@Valid @RequestBody GoogleLoginRequest request) {
    log.info("Received Google login request");

    AuthTokens tokens = googleLoginUseCase.execute(request);

    ResponseCookie refreshCookie = ResponseCookie.from("refresh_token", tokens.refresh())
        .httpOnly(true)
        .secure(true) // Should be true in production (HTTPS)
        .path("/") // valid for both /auth/refresh and /api/auth/refresh
        .maxAge(Duration.ofSeconds(refreshTokenExpirationMs / 1000)) // maxAge is in seconds
        .sameSite("Lax")
        .build();

    return ResponseEntity.ok()
        .header(HttpHeaders.SET_COOKIE, refreshCookie.toString())
        .body(new AuthResponse(tokens.access()));
  }

  @PostMapping("/refresh")
  public ResponseEntity<AuthResponse> refreshSession(
      @CookieValue(name = "refresh_token", required = false) String refreshToken) {
    String newAccessToken = refreshSessionUseCase.execute(refreshToken);
    return ResponseEntity.ok(new AuthResponse(newAccessToken));
  }
}
