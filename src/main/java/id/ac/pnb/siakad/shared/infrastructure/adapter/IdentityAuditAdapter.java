// package id.ac.pnb.siakad.shared.infrastructure.adapter;
//
// import java.util.UUID;
//
// import org.springframework.stereotype.Component;
// import org.springframework.transaction.annotation.Propagation;
// import org.springframework.transaction.annotation.Transactional;
//
// import id.ac.pnb.siakad.shared.application.port.IdentityAuditPort;
// import id.ac.pnb.siakad.shared.infrastructure.entity.IdentityAuditJpaEntity;
// import
// id.ac.pnb.siakad.shared.infrastructure.database.IdentityAuditRepository;
// import lombok.RequiredArgsConstructor;
//
// @Component
// @RequiredArgsConstructor
// public class IdentityAuditAdapter implements IdentityAuditPort {
//
// private final IdentityAuditRepository repository;
//
// @Override
// @Transactional(propagation = Propagation.REQUIRES_NEW)
// public void record(
// String actorUserId,
// String email,
// String targetEmail,
// String targetRole,
// String action,
// String status,
// Integer attemptCount,
// String txReference) {
//
// IdentityAuditJpaEntity entity = new IdentityAuditJpaEntity();
// if (actorUserId != null) {
// entity.setActorUserId(UUID.fromString(actorUserId));
// }
// entity.setEmail(email);
// entity.setTargetEmail(targetEmail);
// entity.setTargetRole(targetRole);
// entity.setAction(action);
// entity.setStatus(status);
// entity.setAttemptCount(attemptCount);
// entity.setTxReference(txReference);
//
// repository.save(entity);
// }
// }
