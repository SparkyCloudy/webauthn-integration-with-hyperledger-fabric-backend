package id.ac.pnb.siakad.wallet.infrastructure.entity;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import id.ac.pnb.siakad.user.infrastructure.database.UserJpaEntity;

@Repository
public interface FabricWalletBackupRepository extends JpaRepository<FabricWalletBackupJpaEntity, UUID> {
  List<FabricWalletBackupJpaEntity> findByUser(UserJpaEntity user);
}
