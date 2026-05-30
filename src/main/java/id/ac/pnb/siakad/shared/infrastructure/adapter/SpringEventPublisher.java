package id.ac.pnb.siakad.shared.infrastructure.adapter;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import id.ac.pnb.siakad.shared.application.port.EventPublisher;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class SpringEventPublisher implements EventPublisher {

  private final ApplicationEventPublisher eventPublisher;

  @Override
  public <T> void publish(T event) {
    eventPublisher.publishEvent(event);
  }
}
