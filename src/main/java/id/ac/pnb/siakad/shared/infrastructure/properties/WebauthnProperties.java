package id.ac.pnb.siakad.shared.infrastructure.properties;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Data;

@Data
@Component
@ConfigurationProperties(prefix = "webauthn")
public class WebauthnProperties {
  private String rpId;
  private String rpName;
  private List<String> origins;
  private long timeoutMillis;
  private String userVerification;
  private boolean requirePrf;
}
