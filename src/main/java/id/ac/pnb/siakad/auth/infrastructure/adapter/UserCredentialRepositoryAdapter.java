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

@Component
public class UserCredentialRepositoryAdapter implements UserCredentialRepository {

  private final UserCredentialJpaRepository jpaRepository;
  private final UserCredentialMapper userCredentialMapper;

  public UserCredentialRepositoryAdapter(UserCredentialJpaRepository jpaRepository, UserCredentialMapper userCredentialMapper) {
    this.jpaRepository = jpaRepository;
    this.userCredentialMapper = userCredentialMapper;
  }

  @Override
  public void save(CredentialRecord record) {
    String credentialIdStr = Base64UrlUtil.encodeToString(record.getCredentialId().getBytes());
    UserCredentialJpaEntity entity = jpaRepository.findById(credentialIdStr)
        .orElse(new UserCredentialJpaEntity());

    // Update entity properties using mapper
    UserCredentialJpaEntity updated = userCredentialMapper.toJpa(record);
    updated.setCreatedAt(entity.getCreatedAt()); // Preserve creation timestamp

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
    String uuidStr = new String(userId.getBytes(), StandardCharsets.UTF_8);
    UUID userIdLong = UUID.fromString(uuidStr);
    return jpaRepository.findByUserId(userIdLong).stream()
        .map(userCredentialMapper::toRecord)
        .collect(Collectors.toList());
  }

  @Override
  public void delete(Bytes credentialId) {
    String credentialIdStr = Base64UrlUtil.encodeToString(credentialId.getBytes());
    jpaRepository.deleteById(credentialIdStr);
  }
}
