package id.ac.pnb.siakad.fabric.domain.model;

import java.util.UUID;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class FabricCaConfig {
  private final UUID id;
  private final String organizationId;
  private final String caUrl;
  private final String caName;
  private final String registrarId;
  private final String registrarSecretEncrypted;
  private final String tlsCaChainPem;
}
