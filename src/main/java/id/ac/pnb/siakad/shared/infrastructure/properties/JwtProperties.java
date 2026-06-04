package id.ac.pnb.siakad.shared.infrastructure.properties;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Data;

@Data
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {
  private String privateKeyPath;
  private String publicKeyPath;
  private Duration accessTokenExpiration;
  private Duration refreshTokenExpiration;
  private String cookieDomain;
  private boolean cookieSecure = true;
  private String cookieSameSite = "Lax";
}
