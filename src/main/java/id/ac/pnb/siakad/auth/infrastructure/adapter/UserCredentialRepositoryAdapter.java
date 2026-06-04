package id.ac.pnb.siakad.auth.infrastructure.adapter;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.security.web.webauthn.api.Bytes;
import org.springframework.security.web.webauthn.api.CredentialRecord;
import org.springframework.security.web.webauthn.management.UserCredentialRepository;
import org.springframework.stereotype.Component;

import com.webauthn4j.util.Base64UrlUtil;

import id.ac.pnb.siakad.auth.infrastructure.database.UserCredentialJpaEntity;
import id.ac.pnb.siakad.auth.infrastructure.database.UserCredentialJpaRepository;
import id.ac.pnb.siakad.auth.infrastructure.mapper.UserCredentialMapper;
import id.ac.pnb.siakad.shared.application.port.AaguidProvider;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class UserCredentialRepositoryAdapter implements UserCredentialRepository {

  private final UserCredentialJpaRepository jpaRepository;
  private final UserCredentialMapper userCredentialMapper;
  private final AaguidProvider aaguidProvider;

  @Override
  public void save(CredentialRecord record) {
    String credentialIdStr = Base64UrlUtil.encodeToString(record.getCredentialId().getBytes());
    UserCredentialJpaEntity entity = jpaRepository.findById(credentialIdStr)
        .orElse(new UserCredentialJpaEntity());

    // Update entity properties using mapper
    UserCredentialJpaEntity updated = userCredentialMapper.toJpa(record);
    updated.setCreatedAt(entity.getCreatedAt()); // Preserve creation timestamp

    // If the label is unnamed or missing, dynamically resolve the friendly name
    // from the AAGUID
    if (updated.getLabel() == null || updated.getLabel().isBlank()
        || "Unnamed Authenticator".equalsIgnoreCase(updated.getLabel())) {
      String aaguid = aaguidProvider.extractAaguid(updated.getAttestationObject());
      if (aaguid != null) {
        updated.setLabel(aaguidProvider.getDeviceName(aaguid));
      }
    }

    jpaRepository.save(updated);
  }

  @Override
  public CredentialRecord findByCredentialId(Bytes credentialId) {
    String credentialIdStr = Base64UrlUtil.encodeToString(credentialId.getBytes());
    return jpaRepository.findById(credentialIdStr)
        .map(userCredentialMapper::toRecord)
        .orElse(null);
  }

  @Override
  public List<CredentialRecord> findByUserId(Bytes userId) {
    UUID userIdLong = bytesToUuid(userId.getBytes());
    return jpaRepository.findByUserId(userIdLong).stream()
        .map(userCredentialMapper::toRecord)
        .collect(Collectors.toList());
  }

  @Override
  public void delete(Bytes credentialId) {
    String credentialIdStr = Base64UrlUtil.encodeToString(credentialId.getBytes());
    jpaRepository.deleteById(credentialIdStr);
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
