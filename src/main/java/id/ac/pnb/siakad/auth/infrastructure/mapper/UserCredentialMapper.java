package id.ac.pnb.siakad.auth.infrastructure.mapper;

import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.mapstruct.Mapper;
import org.springframework.security.web.webauthn.api.AuthenticatorTransport;
import org.springframework.security.web.webauthn.api.Bytes;
import org.springframework.security.web.webauthn.api.CredentialRecord;
import org.springframework.security.web.webauthn.api.ImmutableCredentialRecord;
import org.springframework.security.web.webauthn.api.ImmutablePublicKeyCose;

import com.webauthn4j.util.Base64UrlUtil;

import id.ac.pnb.siakad.auth.infrastructure.database.UserCredentialJpaEntity;

@Mapper(componentModel = "spring")
public abstract class UserCredentialMapper {

  public CredentialRecord toRecord(UserCredentialJpaEntity entity) {
    if (entity == null) {
      return null;
    }

    Set<AuthenticatorTransport> transportSet = new HashSet<>();
    if (entity.getTransports() != null && !entity.getTransports().isBlank()) {
      for (String t : entity.getTransports().split(",")) {
        try {
          transportSet.add(AuthenticatorTransport.valueOf(t.trim().toLowerCase()));
        } catch (Exception e) {
          try {
            transportSet.add(AuthenticatorTransport.valueOf(t.trim().toUpperCase()));
          } catch (Exception e2) {
            // Ignore unrecognized transports
          }
        }
      }
    }

    return ImmutableCredentialRecord.builder()
        .credentialId(new Bytes(Base64UrlUtil.decode(entity.getCredentialId())))
        .userEntityUserId(new Bytes(entity.getUserId().toString().getBytes(StandardCharsets.UTF_8)))
        .publicKey(ImmutablePublicKeyCose.fromBase64(entity.getPublicKey()))
        .label(entity.getLabel())
        .signatureCount(entity.getSignatureCount())
        .backupEligible(entity.getBackupEligible() != null ? entity.getBackupEligible() : false)
        .backupState(entity.getBackupState() != null ? entity.getBackupState() : false)
        .transports(transportSet)
        .created(entity.getCreatedAt())
        .lastUsed(entity.getLastUsed())
        .build();
  }

  public UserCredentialJpaEntity toJpa(CredentialRecord record) {
    if (record == null) {
      return null;
    }

    UserCredentialJpaEntity entity = new UserCredentialJpaEntity();
    entity.setCredentialId(Base64UrlUtil.encodeToString(record.getCredentialId().getBytes()));

    String uuidStr = new String(record.getUserEntityUserId().getBytes(), StandardCharsets.UTF_8);
    entity.setUserId(UUID.fromString(uuidStr));

    entity.setPublicKey(Base64UrlUtil.encodeToString(record.getPublicKey().getBytes()));
    entity.setLabel(record.getLabel());
    entity.setSignatureCount((int) record.getSignatureCount());
    entity.setBackupEligible(record.isBackupEligible());
    entity.setBackupState(record.isBackupState());

    if (record.getTransports() != null) {
      entity.setTransports(record.getTransports().stream()
          .map(AuthenticatorTransport::getValue)
          .collect(Collectors.joining(",")));
    }

    return entity;
  }
}
