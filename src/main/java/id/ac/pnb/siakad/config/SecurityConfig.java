package id.ac.pnb.siakad.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

import id.ac.pnb.siakad.webauthn.WebauthnProperties;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

  private final WebauthnProperties webauthnProperties;

  public SecurityConfig(WebauthnProperties webauthnProperties) {
    this.webauthnProperties = webauthnProperties;
  }

  @Bean
  public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    http
        .authorizeHttpRequests(authorize -> authorize
            .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
            .anyRequest().authenticated())
        .webAuthn(webAuthn -> webAuthn
            .rpName(webauthnProperties.getRpName())
            .rpId(webauthnProperties.getRpId())
            .allowedOrigins(webauthnProperties.getOrigins().toArray(new String[0])))
        .csrf(csrf -> csrf.disable()); // disable CSRF for simplicity in API

    return http.build();
  }
}
