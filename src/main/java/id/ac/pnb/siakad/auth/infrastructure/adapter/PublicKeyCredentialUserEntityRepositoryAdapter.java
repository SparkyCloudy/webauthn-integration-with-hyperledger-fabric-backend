package id.ac.pnb.siakad.auth.infrastructure.adapter;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import org.springframework.security.web.webauthn.api.Bytes;
import org.springframework.security.web.webauthn.api.ImmutablePublicKeyCredentialUserEntity;
import org.springframework.security.web.webauthn.api.PublicKeyCredentialUserEntity;
import org.springframework.security.web.webauthn.management.PublicKeyCredentialUserEntityRepository;
import org.springframework.stereotype.Component;

import id.ac.pnb.siakad.user.application.dto.UserProfile;
import id.ac.pnb.siakad.user.application.port.UserQueryGateway;

@Component
public class PublicKeyCredentialUserEntityRepositoryAdapter implements PublicKeyCredentialUserEntityRepository {

  private final UserQueryGateway userQueryGateway;

  public PublicKeyCredentialUserEntityRepositoryAdapter(UserQueryGateway userQueryGateway) {
    this.userQueryGateway = userQueryGateway;
  }

  @Override
  public PublicKeyCredentialUserEntity findByUsername(String username) {
    return userQueryGateway.findByEmail(username)
        .map(this::toUserEntity)
        .orElse(null);
  }

  @Override
  public PublicKeyCredentialUserEntity findById(Bytes id) {
    try {
      String uuidStr = new String(id.getBytes(), StandardCharsets.UTF_8);
      UUID userId = UUID.fromString(uuidStr);
      UserProfile user = userQueryGateway.findById(userId);
      if (user == null) {
        return null;
      }
      return toUserEntity(user);
    } catch (Exception e) {
      return null;
    }
  }

  @Override
  public void save(PublicKeyCredentialUserEntity userEntity) {
    // No-op: User lifecycle is managed strictly by the user module
  }

  @Override
  public void delete(Bytes id) {
    // No-op: User lifecycle is managed strictly by the user module
  }

  private PublicKeyCredentialUserEntity toUserEntity(UserProfile user) {
    return ImmutablePublicKeyCredentialUserEntity.builder()
        .id(new Bytes(user.id().toString().getBytes(StandardCharsets.UTF_8)))
        .name(user.email())
        .displayName(user.displayName() != null ? user.displayName() : user.email())
        .build();
  }
}
