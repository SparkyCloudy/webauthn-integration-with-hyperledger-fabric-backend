package id.ac.pnb.siakad.fabric.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import lombok.Getter;
import lombok.Setter;

@Configuration
@ConfigurationProperties(prefix = "fabric.gateway")
@Getter
@Setter
public class FabricGatewayProperties {
  private String endpoint;
  private String channel;
  private String chaincode;
  private String mspId;
  private String tlsCertPath;
  private String clientCertPath;
  private String clientKeyPath;
}
