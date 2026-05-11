package id.ac.pnb.siakad.shared.infrastructure.properties;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Data;

@Data
@Component
@ConfigurationProperties(prefix = "frontend")
public class FrontendProperties {
  private List<String> url;
}
