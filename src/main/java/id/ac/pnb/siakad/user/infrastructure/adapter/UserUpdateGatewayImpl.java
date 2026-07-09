package id.ac.pnb.siakad.user.infrastructure.adapter;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import id.ac.pnb.siakad.shared.application.port.LoggerGateway;
import id.ac.pnb.siakad.user.application.port.UserUpdateGateway;
import id.ac.pnb.siakad.user.domain.User;
import id.ac.pnb.siakad.user.domain.UserDisplayName;
import id.ac.pnb.siakad.user.domain.UserRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
class UserUpdateGatewayImpl implements UserUpdateGateway {

  private final UserRepository userRepository;
  private final LoggerGateway logger;

  @Override
  public void updateProfile(UUID id, String displayName, String picture) {
    logger.info("Updating user profile for ID: {}", id);
    User user = userRepository.findById(id);

    UserDisplayName uDisplayName = (displayName != null && !displayName.isBlank())
        ? new UserDisplayName(displayName)
        : null;

    user.updateProfile(uDisplayName, picture);
    userRepository.save(user);
  }
}
