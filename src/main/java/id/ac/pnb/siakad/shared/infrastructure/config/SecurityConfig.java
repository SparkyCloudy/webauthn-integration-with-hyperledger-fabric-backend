package id.ac.pnb.siakad.shared.infrastructure.config;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.ObjectPostProcessor;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.webauthn.authentication.WebAuthnAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import id.ac.pnb.siakad.shared.api.dto.ErrorResponse;
import id.ac.pnb.siakad.shared.infrastructure.properties.FrontendProperties;
import id.ac.pnb.siakad.shared.infrastructure.properties.WebauthnProperties;
import id.ac.pnb.siakad.user.application.port.UserQueryGateway;
import lombok.RequiredArgsConstructor;
import tools.jackson.databind.ObjectMapper;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

  private final FrontendProperties frontendProperties;
  private final WebauthnProperties webauthnProperties;
  private final JwtAuthenticationFilter jwtAuthenticationFilter;
  private final ObjectMapper objectMapper;
  private final UserQueryGateway userQueryGateway;
  private final ObjectPostProcessor<WebAuthnAuthenticationFilter> webauthnAuthenticationFilterPostProcessor;

  @Bean
  public SecurityFilterChain securityFilterChain(HttpSecurity http, CorsConfigurationSource configurationSource)
      throws Exception {
    http
        .cors(cors -> cors.configurationSource(configurationSource))
        .csrf(csrf -> csrf.disable())
        .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .formLogin(formLogin -> formLogin.disable())
        .authorizeHttpRequests(authorize -> authorize
            .requestMatchers("/v3/api-docs/**", "/swagger-ui", "/swagger-ui/**", "/swagger-ui.html").permitAll()
            .requestMatchers(HttpMethod.GET, "/.well-known/webauthn").permitAll()
            .requestMatchers(HttpMethod.POST, "/api/auth/google", "/api/auth/refresh", "/api/fabric/debug/**").permitAll()
            .requestMatchers("/api/admin/**").hasRole("ADMIN")
            .anyRequest().authenticated())
        .exceptionHandling(exception -> exception
            .authenticationEntryPoint((request, response, authException) -> writeErrorResponse(
                response,
                HttpStatus.UNAUTHORIZED,
                "Unauthorized"))
            .accessDeniedHandler((request, response, accessDeniedException) -> writeErrorResponse(
                response,
                HttpStatus.FORBIDDEN,
                "Forbidden")))
        .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
        .webAuthn(webAuthn -> webAuthn
            .rpName(webauthnProperties.getRpName())
            .rpId(webauthnProperties.getRpId())
            .allowedOrigins(getCleanWebAuthnOrigins().toArray(new String[0]))
            .withObjectPostProcessor(webauthnAuthenticationFilterPostProcessor));

    return http.build();
  }

  @Primary
  @Bean
  public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration configuration = new CorsConfiguration();
    configuration.setAllowedOrigins(getCleanFrontendUrls());
    configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
    configuration.setAllowedHeaders(Arrays.asList("*"));
    configuration.setAllowCredentials(true);
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", configuration);
    return source;
  }

  private List<String> getCleanFrontendUrls() {
    if (frontendProperties.getUrl() == null) {
      return List.of();
    }
    return frontendProperties.getUrl().stream()
        .map(url -> url.endsWith("/") ? url.substring(0, url.length() - 1) : url)
        .toList();
  }

  private List<String> getCleanWebAuthnOrigins() {
    if (webauthnProperties.getOrigins() == null) {
      return List.of();
    }
    return webauthnProperties.getOrigins().stream()
        .map(url -> url.endsWith("/") ? url.substring(0, url.length() - 1) : url)
        .toList();
  }

  @Bean
  public UserDetailsService userDetailsService() {
    return username -> userQueryGateway.findByEmail(username)
        .map(user -> org.springframework.security.core.userdetails.User.withUsername(user.email())
            .password("")
            .roles(user.role())
            .build())
        .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
  }

  private void writeErrorResponse(
      jakarta.servlet.http.HttpServletResponse response,
      HttpStatus status,
      String message) throws IOException {
    ErrorResponse body = new ErrorResponse(message, status.value(), List.of(message));
    response.setStatus(status.value());
    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
    objectMapper.writeValue(response.getWriter(), body);
  }
}
