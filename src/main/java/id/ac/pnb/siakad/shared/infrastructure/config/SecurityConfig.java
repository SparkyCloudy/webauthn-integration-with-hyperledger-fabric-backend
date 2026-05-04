package id.ac.pnb.siakad.shared.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

import id.ac.pnb.siakad.auth.infrastructure.webauthn.WebauthnProperties;
import lombok.RequiredArgsConstructor;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

  private final WebauthnProperties webauthnProperties;

  @Bean
  public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    http
        .authorizeHttpRequests(
            authorize -> authorize.requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                .requestMatchers("/api/admin/lecturers/register").permitAll().anyRequest().authenticated())
        .webAuthn(webAuthn -> webAuthn.rpName(webauthnProperties.getRpName()).rpId(webauthnProperties.getRpId())
            .allowedOrigins(webauthnProperties.getOrigins().toArray(new String[0])))
        .csrf(csrf -> csrf.disable());

    return http.build();
  }
}
