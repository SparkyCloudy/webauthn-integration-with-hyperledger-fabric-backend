package id.ac.pnb.siakad.user.infrastructure.database;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserJpaRepository extends JpaRepository<UserJpaEntity, UUID> {
  <T> Optional<T> findById(UUID id, Class<T> type);

  <T> Optional<T> findByEmail(String email, Class<T> type);

  <T> Page<T> findAllBy(Pageable pageable, Class<T> type);
}
