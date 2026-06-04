package id.ac.pnb.siakad.auth.infrastructure.adapter;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import id.ac.pnb.siakad.auth.api.dto.AuthResponse;
import id.ac.pnb.siakad.auth.application.port.JwtGateway;
import id.ac.pnb.siakad.fabric.application.port.FabricWalletQueryGateway;
import id.ac.pnb.siakad.shared.infrastructure.properties.JwtProperties;
import id.ac.pnb.siakad.user.application.dto.UserProfile;
import id.ac.pnb.siakad.user.application.port.UserQueryGateway;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
public class WebAuthnSuccessHandler implements AuthenticationSuccessHandler {

  private final UserQueryGateway userQueryGateway;
  private final JwtGateway jwtGateway;
  private final ObjectMapper objectMapper;
  private final JwtProperties jwtProperties;
  private final FabricWalletQueryGateway fabricWalletQueryGateway;

  @Override
  public void onAuthenticationSuccess(
      HttpServletRequest request,
      HttpServletResponse response,
      Authentication authentication) throws IOException, ServletException {

    String email = authentication.getName();
    UserProfile profile = userQueryGateway.findByEmail(email)
        .orElseThrow(() -> new UsernameNotFoundException("User not found by email: " + email));

    Map<String, Object> claims = new HashMap<>();
    claims.put("email", profile.email());
    claims.put("display_name", profile.displayName());
    claims.put("picture", profile.picture());
    claims.put("role", profile.role());
    
    boolean isEnrollmentCompleted = fabricWalletQueryGateway.findWalletByUserId(profile.id()).isPresent();
    claims.put("is_enrollment_completed", isEnrollmentCompleted);

    String authCredentialId = (String) request.getAttribute("webauthn_credential_id");
    if (authCredentialId != null) {
      claims.put("auth_credential_id", authCredentialId);
    }

    String accessToken = jwtGateway.generateAccessToken(claims, profile.id().toString());
    String refreshToken = jwtGateway.generateRefreshToken(claims, profile.id().toString());

    ResponseCookie.ResponseCookieBuilder cookieBuilder = ResponseCookie.from("refresh_token", refreshToken)
        .httpOnly(true)
        .secure(jwtProperties.isCookieSecure())
        .path("/")
        .maxAge(jwtProperties.getRefreshTokenExpiration())
        .sameSite(jwtProperties.getCookieSameSite());

    if (jwtProperties.getCookieDomain() != null && !jwtProperties.getCookieDomain().isBlank()) {
      cookieBuilder.domain(jwtProperties.getCookieDomain());
    }

    ResponseCookie refreshCookie = cookieBuilder.build();

    response.setStatus(HttpServletResponse.SC_OK);
    response.setHeader(HttpHeaders.SET_COOKIE, refreshCookie.toString());
    response.setContentType(MediaType.APPLICATION_JSON_VALUE);

    AuthResponse authResponse = new AuthResponse(accessToken);
    objectMapper.writeValue(response.getWriter(), authResponse);
  }
}
