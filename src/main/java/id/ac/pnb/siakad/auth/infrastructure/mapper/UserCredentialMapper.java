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

    var builder = ImmutableCredentialRecord.builder()
        .credentialId(new Bytes(Base64UrlUtil.decode(entity.getCredentialId())))
        .userEntityUserId(new Bytes(uuidToBytes(entity.getUserId())))
        .publicKey(ImmutablePublicKeyCose.fromBase64(entity.getPublicKey()))
        .label(entity.getLabel())
        .signatureCount(entity.getSignatureCount())
        .backupEligible(entity.getBackupEligible() != null ? entity.getBackupEligible() : false)
        .backupState(entity.getBackupState() != null ? entity.getBackupState() : false)
        .transports(transportSet)
        .created(entity.getCreatedAt())
        .lastUsed(entity.getLastUsed())
        .uvInitialized(entity.getUvInitialized() != null ? entity.getUvInitialized() : false);

    if (entity.getAttestationObject() != null && !entity.getAttestationObject().isBlank()) {
      builder.attestationObject(new Bytes(Base64UrlUtil.decode(entity.getAttestationObject())));
    }
    if (entity.getAttestationClientDataJson() != null && !entity.getAttestationClientDataJson().isBlank()) {
      builder.attestationClientDataJSON(new Bytes(Base64UrlUtil.decode(entity.getAttestationClientDataJson())));
    }

    return builder.build();
  }

  public UserCredentialJpaEntity toJpa(CredentialRecord record) {
    if (record == null) {
      return null;
    }

    UserCredentialJpaEntity entity = new UserCredentialJpaEntity();
    entity.setCredentialId(Base64UrlUtil.encodeToString(record.getCredentialId().getBytes()));

    entity.setUserId(bytesToUuid(record.getUserEntityUserId().getBytes()));

    entity.setPublicKey(Base64UrlUtil.encodeToString(record.getPublicKey().getBytes()));
    entity.setLabel(record.getLabel());
    entity.setSignatureCount((int) record.getSignatureCount());
    entity.setBackupEligible(record.isBackupEligible());
    entity.setBackupState(record.isBackupState());
    entity.setUvInitialized(record.isUvInitialized());

    if (record.getAttestationObject() != null) {
      entity.setAttestationObject(Base64UrlUtil.encodeToString(record.getAttestationObject().getBytes()));
    }
    if (record.getAttestationClientDataJSON() != null) {
      entity
          .setAttestationClientDataJson(Base64UrlUtil.encodeToString(record.getAttestationClientDataJSON().getBytes()));
    }

    if (record.getTransports() != null) {
      entity.setTransports(record.getTransports().stream()
          .map(AuthenticatorTransport::getValue)
          .collect(Collectors.joining(",")));
    }

    return entity;
  }

  private byte[] uuidToBytes(UUID uuid) {
    if (uuid == null) {
      return null;
    }
    java.nio.ByteBuffer bb = java.nio.ByteBuffer.allocate(16);
    bb.putLong(uuid.getMostSignificantBits());
    bb.putLong(uuid.getLeastSignificantBits());
    return bb.array();
  }

  private UUID bytesToUuid(byte[] bytes) {
    if (bytes == null || bytes.length != 16) {
      if (bytes != null && bytes.length == 36) {
        return UUID.fromString(new String(bytes, StandardCharsets.UTF_8));
      }
      throw new IllegalArgumentException("Invalid UUID byte array length: " + (bytes != null ? bytes.length : 0));
    }
    java.nio.ByteBuffer bb = java.nio.ByteBuffer.wrap(bytes);
    long high = bb.getLong();
    long low = bb.getLong();
    return new UUID(high, low);
  }
}
