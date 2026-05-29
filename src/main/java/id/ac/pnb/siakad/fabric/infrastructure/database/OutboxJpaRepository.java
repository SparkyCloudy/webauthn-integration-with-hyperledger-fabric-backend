package id.ac.pnb.siakad.fabric.infrastructure.database;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;

@Repository
public interface OutboxJpaRepository extends JpaRepository<OutboxJpaEntity, UUID> {
  List<OutboxJpaEntity> findByStatusOrderByCreatedAtAsc(String status, Pageable pageable);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("SELECT o FROM OutboxJpaEntity o WHERE o.id IN :ids")
  List<OutboxJpaEntity> findAllByIdForUpdate(@Param("ids") List<UUID> ids);
}

