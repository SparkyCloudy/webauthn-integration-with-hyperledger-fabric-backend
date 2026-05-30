package id.ac.pnb.siakad.shared.application.port;

public interface EventPublisher {
  <T> void publish(T event);
}
