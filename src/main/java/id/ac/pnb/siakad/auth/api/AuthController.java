package id.ac.pnb.siakad.auth.api;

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
import id.ac.pnb.siakad.shared.infrastructure.properties.JwtProperties;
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
  private final JwtProperties jwtProperties;

  @PostMapping("/google")
  public ResponseEntity<AuthResponse> authenticateWithGoogle(@Valid @RequestBody GoogleLoginRequest request) {
    log.info("Received Google login request");

    AuthTokens tokens = googleLoginUseCase.execute(request);

    ResponseCookie.ResponseCookieBuilder cookieBuilder = ResponseCookie.from("refresh_token", tokens.refresh())
        .httpOnly(true)
        .secure(jwtProperties.isCookieSecure())
        .path("/")
        .maxAge(jwtProperties.getRefreshTokenExpiration())
        .sameSite(jwtProperties.getCookieSameSite());

    if (jwtProperties.getCookieDomain() != null && !jwtProperties.getCookieDomain().isBlank()) {
      cookieBuilder.domain(jwtProperties.getCookieDomain());
    }

    ResponseCookie refreshCookie = cookieBuilder.build();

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
