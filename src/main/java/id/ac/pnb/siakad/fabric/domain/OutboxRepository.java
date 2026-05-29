package id.ac.pnb.siakad.fabric.domain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import id.ac.pnb.siakad.fabric.domain.model.OutboxMessage;

public interface OutboxRepository {
  void save(OutboxMessage message);
  Optional<OutboxMessage> findById(UUID id);
  List<OutboxMessage> findPendingMessages(int limit);
  Optional<OutboxMessage> findByAggregateId(UUID aggregateId);
  List<OutboxMessage> findAllByIdForUpdate(List<UUID> ids);
}
