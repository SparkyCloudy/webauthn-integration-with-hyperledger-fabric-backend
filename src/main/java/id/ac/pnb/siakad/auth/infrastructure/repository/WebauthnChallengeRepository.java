package id.ac.pnb.siakad.auth.infrastructure.repository;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import id.ac.pnb.siakad.auth.infrastructure.entity.WebauthnChallengeJpaEntity;

@Repository
public interface WebauthnChallengeRepository extends JpaRepository<WebauthnChallengeJpaEntity, UUID> {
}