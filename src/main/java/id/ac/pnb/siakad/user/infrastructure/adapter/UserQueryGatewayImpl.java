package id.ac.pnb.siakad.user.infrastructure.adapter;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import id.ac.pnb.siakad.shared.application.gateway.LoggerGateway;
import id.ac.pnb.siakad.user.application.dto.UserProfile;
import id.ac.pnb.siakad.user.application.exceptions.UserNotFoundException;
import id.ac.pnb.siakad.user.application.port.UserQueryGateway;
import id.ac.pnb.siakad.user.domain.UserEmail;
import id.ac.pnb.siakad.user.infrastructure.database.UserJpaEntity;
import id.ac.pnb.siakad.user.infrastructure.database.UserJpaRepository;
import id.ac.pnb.siakad.user.infrastructure.mapper.UserMapper;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class UserQueryGatewayImpl implements UserQueryGateway {

  private final LoggerGateway logger;
  private final UserJpaRepository userJpaRepository;
  private final UserMapper userMapper;

  @Override
  public UserProfile findById(UUID id) {
    var entity = userJpaRepository.findById(id, UserJpaEntity.class)
        .orElseThrow(() -> new UserNotFoundException());
    return userMapper.toProfile(entity);
  }

  @Override
  public Optional<UserProfile> findByEmail(UserEmail email) {
    var entity = userJpaRepository.findByEmail(email.value(), UserJpaEntity.class);

    return entity.map(userMapper::toProfile).or(() -> {
      logger.warn("User not found by email: {}", email.value());
      return Optional.empty();
    });
  }

  @Override
  public Optional<List<UserProfile>> findAll(int page, int pageSize) {
    var pageRequest = Pageable.ofSize(pageSize).withPage(page);
    var entities = userJpaRepository.findAllBy(pageRequest, UserJpaEntity.class).getContent();

    if (entities.isEmpty()) {
      logger.warn("No users entries found for page: {} with page size: {}", page, pageSize);
      return Optional.empty();
    }

    return Optional.of(userMapper.toProfile(entities));
  }

}
