package id.ac.pnb.siakad.shared.infrastructure.config;

import java.io.IOException;
import java.util.Collections;
import java.util.Locale;
import java.util.Map;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.security.web.authentication.preauth.PreAuthenticatedAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import id.ac.pnb.siakad.auth.application.gateway.JwtGateway;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

  private final JwtGateway jwtGateway;

  @Override
  protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {
    final String authHeader = request.getHeader("Authorization");
    final String jwt;
    final String userId;

    if (authHeader == null || !authHeader.startsWith("Bearer ")) {
      filterChain.doFilter(request, response);
      return;
    }

    jwt = authHeader.substring(7);

    if (jwtGateway.isTokenValid(jwt)) {
      userId = jwtGateway.extractUserId(jwt);
      if (userId != null && SecurityContextHolder.getContext().getAuthentication() == null) {
        Map<String, Object> claims = jwtGateway.extractClaims(jwt);
        String role = String.valueOf(claims.getOrDefault("role", "student"));
        String authority = "ROLE_" + role.toUpperCase(Locale.ROOT);

        PreAuthenticatedAuthenticationToken authToken = new PreAuthenticatedAuthenticationToken(
            claims.get("display_name"),
            null,
            Collections.singletonList(new SimpleGrantedAuthority(authority)));
        authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        SecurityContextHolder.getContext().setAuthentication(authToken);
      }
    }
    filterChain.doFilter(request, response);
  }
}
