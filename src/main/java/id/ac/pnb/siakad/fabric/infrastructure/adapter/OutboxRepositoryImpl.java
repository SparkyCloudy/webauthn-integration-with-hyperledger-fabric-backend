package id.ac.pnb.siakad.fabric.infrastructure.adapter;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import id.ac.pnb.siakad.fabric.domain.OutboxRepository;
import id.ac.pnb.siakad.fabric.domain.model.OutboxMessage;
import id.ac.pnb.siakad.fabric.infrastructure.database.OutboxJpaRepository;
import id.ac.pnb.siakad.fabric.infrastructure.mapper.FabricDomainMapper;
import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class OutboxRepositoryImpl implements OutboxRepository {

  private final OutboxJpaRepository jpaRepository;
  private final FabricDomainMapper mapper;

  @Override
  public void save(OutboxMessage message) {
    var jpaEntity = mapper.toJpa(message);
    jpaRepository.save(jpaEntity);
  }

  @Override
  public Optional<OutboxMessage> findById(UUID id) {
    return jpaRepository.findById(id).map(mapper::toDomain);
  }

  @Override
  public List<OutboxMessage> findPendingMessages(int limit) {
    Pageable pageable = PageRequest.of(0, limit);
    return jpaRepository.findByStatusOrderByCreatedAtAsc("PENDING", pageable)
        .stream()
        .map(mapper::toDomain)
        .collect(Collectors.toList());
  }

  @Override
  public Optional<OutboxMessage> findByAggregateId(UUID aggregateId) {
    return jpaRepository.findAll().stream()
        .filter(entity -> entity.getAggregateId().equals(aggregateId))
        .map(mapper::toDomain)
        .findFirst();
  }

  @Override
  public List<OutboxMessage> findAllByIdForUpdate(List<UUID> ids) {
    if (ids == null || ids.isEmpty()) {
      return java.util.Collections.emptyList();
    }
    return jpaRepository.findAllByIdForUpdate(ids).stream()
        .map(mapper::toDomain)
        .collect(Collectors.toList());
  }
}
