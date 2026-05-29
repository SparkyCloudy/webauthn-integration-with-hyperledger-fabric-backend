package id.ac.pnb.siakad.fabric.application.port;

public interface OutboxTriggerGateway {
  /**
   * Dynamically awakens the outbox processor to handle newly created outbox messages.
   */
  void trigger();
}
