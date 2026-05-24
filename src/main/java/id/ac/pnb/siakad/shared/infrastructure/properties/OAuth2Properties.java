package id.ac.pnb.siakad.shared.infrastructure.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Data;

@Data
@Component
@ConfigurationProperties(prefix = "oauth2")
public class OAuth2Properties {
  private String googleClientId;
}
