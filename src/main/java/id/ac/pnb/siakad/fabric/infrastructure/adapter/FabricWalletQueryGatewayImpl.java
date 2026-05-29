package id.ac.pnb.siakad.fabric.infrastructure.adapter;

import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Component;

import id.ac.pnb.siakad.fabric.application.dto.EncryptedData;
import id.ac.pnb.siakad.fabric.application.dto.FabricWalletResponse;
import id.ac.pnb.siakad.fabric.application.port.FabricWalletQueryGateway;
import id.ac.pnb.siakad.fabric.infrastructure.database.FabricIdentityJpaRepository;
import id.ac.pnb.siakad.shared.application.port.LoggerGateway;
import tools.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class FabricWalletQueryGatewayImpl implements FabricWalletQueryGateway {

  private final FabricIdentityJpaRepository jpaRepository;
  private final ObjectMapper objectMapper;
  private final LoggerGateway log;

  @Override
  public Optional<FabricWalletResponse> findWalletByUserId(UUID userId) {
    return jpaRepository.findByUserId(userId).map(entity -> {
      try {
        EncryptedData privateKeyDto = objectMapper.readValue(entity.getEncryptedPrivateKey(), EncryptedData.class);
        EncryptedData dekDto = objectMapper.readValue(entity.getEncryptedDek(), EncryptedData.class);

        return new FabricWalletResponse(
            entity.getId(),
            entity.getEnrollmentId(),
            entity.getOrganizationId(),
            entity.getX509Certificate(),
            privateKeyDto,
            dekDto,
            entity.getWebauthnCredentialId()
        );
      } catch (Exception e) {
        log.error("Failed to map wallet projection for user {}: {}", userId, e.getMessage());
        throw new RuntimeException("Wallet projection failed: " + e.getMessage(), e);
      }
    });
  }
}
