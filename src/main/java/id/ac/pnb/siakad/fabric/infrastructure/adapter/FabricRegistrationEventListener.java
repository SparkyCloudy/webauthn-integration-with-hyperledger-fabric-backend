package id.ac.pnb.siakad.fabric.infrastructure.adapter;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import id.ac.pnb.siakad.fabric.application.usecases.PreRegisterFabricIdentityUseCase;
import id.ac.pnb.siakad.shared.application.port.LoggerGateway;
import id.ac.pnb.siakad.user.application.dto.UserPreRegisteredEvent;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class FabricRegistrationEventListener {

  private final PreRegisterFabricIdentityUseCase preRegisterFabricIdentityUseCase;
  private final LoggerGateway log;

  // Runs immediately and synchronously upon event publication
  @EventListener
  public void onUserPreRegistered(UserPreRegisteredEvent event) {
    log.info("Domain event received: UserPreRegisteredEvent for {}. Commencing automated Fabric CA registration...",
        event.email());
    try {
      preRegisterFabricIdentityUseCase.execute(event.email(), event.role());
      log.info("Automated Fabric CA registration successfully executed for: {}", event.email());
    } catch (Exception e) {
      log.error("Failed to automatically pre-register Fabric identity for {}: {}", event.email(), e.getMessage(), e);
    }
  }
}
