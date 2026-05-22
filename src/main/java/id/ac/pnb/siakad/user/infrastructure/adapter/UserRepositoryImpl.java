package id.ac.pnb.siakad.user.infrastructure.adapter;

import java.util.UUID;

import org.springframework.stereotype.Service;

import id.ac.pnb.siakad.shared.application.gateway.LoggerGateway;
import id.ac.pnb.siakad.user.domain.User;
import id.ac.pnb.siakad.user.domain.UserRepository;
import id.ac.pnb.siakad.user.infrastructure.database.UserJpaRepository;
import id.ac.pnb.siakad.user.infrastructure.mapper.UserMapper;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
class UserRepositoryImpl implements UserRepository {

  private final LoggerGateway logger;
  private final UserJpaRepository userJpaRepository;
  private final UserMapper userMapper;

  @Override
  public void save(User user) {
    userJpaRepository.save(userMapper.toJpa(user));
  }

  @Override
  public User findById(UUID id) {
    return userJpaRepository.findById(id)
        .map(userMapper::toDomain)
        .orElseThrow(() -> {
          logger.error("User with id {} not found", id);
          return new RuntimeException("User not found");
        });
  }
}
