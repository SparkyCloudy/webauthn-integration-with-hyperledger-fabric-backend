// package id.ac.pnb.siakad.auth.infrastructure.adapter;
//
// import java.util.Optional;
// import java.util.UUID;
// import org.springframework.stereotype.Component;
// import
// id.ac.pnb.siakad.auth.application.port.WebauthnChallengeRepositoryPort;
// import id.ac.pnb.siakad.auth.domain.aggregate.WebauthnChallenge;
// import
// id.ac.pnb.siakad.auth.infrastructure.entity.WebauthnChallengeJpaEntity;
// import
// id.ac.pnb.siakad.auth.infrastructure.repository.WebauthnChallengeRepository;
// import lombok.RequiredArgsConstructor;
//
// @Component
// @RequiredArgsConstructor
// public class WebauthnChallengeAdapter implements
// WebauthnChallengeRepositoryPort {
//
// private final WebauthnChallengeRepository repository;
//
// @Override
// public WebauthnChallenge save(WebauthnChallenge challenge) {
// WebauthnChallengeJpaEntity entity = new WebauthnChallengeJpaEntity();
// entity.setId(challenge.getId());
// entity.setChallenge(challenge.getChallenge());
// entity.setPurpose(challenge.getPurpose());
// entity.setUserHandle(challenge.getUserHandle());
// entity.setExpiresAt(challenge.getExpiresAt());
// entity.setConsumedAt(challenge.getConsumedAt());
//
// WebauthnChallengeJpaEntity saved = repository.save(entity);
// return mapToDomain(saved);
// }
//
// @Override
// public Optional<WebauthnChallenge> findById(UUID id) {
// return repository.findById(id).map(this::mapToDomain);
// }
//
// private WebauthnChallenge mapToDomain(WebauthnChallengeJpaEntity entity) {
// return new WebauthnChallenge(
// entity.getId(),
// entity.getChallenge(),
// entity.getPurpose(),
// entity.getUserHandle(),
// entity.getExpiresAt(),
// entity.getConsumedAt()
// );
// }
// }
