package id.ac.pnb.siakad.webauthn;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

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
