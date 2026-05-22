// package id.ac.pnb.siakad.auth.infrastructure.webauthn;
//
// import java.util.Optional;
//
// import org.springframework.security.web.webauthn.api.Bytes;
// import
// org.springframework.security.web.webauthn.api.ImmutablePublicKeyCredentialUserEntity;
// import
// org.springframework.security.web.webauthn.api.PublicKeyCredentialUserEntity;
// import
// org.springframework.security.web.webauthn.management.PublicKeyCredentialUserEntityRepository;
// import org.springframework.stereotype.Repository;
//
// import
// id.ac.pnb.siakad.auth.infrastructure.repository.WebauthnCredentialRepository;
// import id.ac.pnb.siakad.user.infrastructure.database.UserJpaEntity;
// import id.ac.pnb.siakad.user.infrastructure.database.UserJpaRepository;
// import lombok.RequiredArgsConstructor;
//
// @Repository
// @RequiredArgsConstructor
// public class JpaPublicKeyCredentialUserEntityRepository implements
// PublicKeyCredentialUserEntityRepository {
//
// private final UserJpaRepository userRepository;
// private final WebauthnCredentialRepository webauthnCredentialRepository;
//
// @Override
// public PublicKeyCredentialUserEntity findById(Bytes id) {
// return userRepository.findByUserHandle(id.getBytes())
// .map(this::toEntity)
// .orElse(null);
// }
//
// @Override
// public PublicKeyCredentialUserEntity findByUsername(String username) {
// return userRepository.findByUsername(username)
// .map(this::toEntity)
// .orElse(null);
// }
//
// @Override
// public void save(PublicKeyCredentialUserEntity userEntity) {
// Optional<UserJpaEntity> existing =
// userRepository.findByUserHandle(userEntity.getId().getBytes());
// existing.ifPresentOrElse(user -> {
// user.setEmail(userEntity.getName());
// user.setDisplayName(userEntity.getDisplayName());
// userRepository.save(user);
// }, () -> {
// UserJpaEntity user = new UserJpaEntity();
// user.setEmail(userEntity.getName());
// user.setDisplayName(userEntity.getDisplayName());
// userRepository.save(user);
// });
// }
//
// @Override
// public void delete(Bytes id) {
// userRepository.findByUserHandle(id.getBytes()).ifPresent(userRepository::delete);
// }
//
// private PublicKeyCredentialUserEntity toEntity(UserJpaEntity user) {
// return ImmutablePublicKeyCredentialUserEntity.builder()
// .id(new Bytes(user.getUserHandle().getBytes()))
// .name(user.getEmail())
// .displayName(user.getDisplayName())
// .build();
// }
// }
