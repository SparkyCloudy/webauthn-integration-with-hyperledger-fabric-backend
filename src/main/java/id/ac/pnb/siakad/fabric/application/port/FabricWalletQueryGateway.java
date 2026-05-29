package id.ac.pnb.siakad.fabric.application.port;

import java.util.Optional;
import java.util.UUID;

import id.ac.pnb.siakad.fabric.application.dto.FabricWalletResponse;

public interface FabricWalletQueryGateway {
  Optional<FabricWalletResponse> findWalletByUserId(UUID userId);
}
