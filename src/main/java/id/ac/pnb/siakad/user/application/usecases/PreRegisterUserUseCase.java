package id.ac.pnb.siakad.user.application.usecases;

import id.ac.pnb.siakad.shared.application.UseCase;
import id.ac.pnb.siakad.shared.application.port.LoggerGateway;
import id.ac.pnb.siakad.user.application.dto.UserProfile;
import id.ac.pnb.siakad.user.application.exceptions.UserAlreadyExists;
import id.ac.pnb.siakad.user.application.exceptions.UserRegistrationFailedException;
import id.ac.pnb.siakad.user.application.port.UserQueryGateway;
import id.ac.pnb.siakad.user.domain.User;
import id.ac.pnb.siakad.user.domain.UserEmail;
import id.ac.pnb.siakad.user.domain.UserRepository;
import id.ac.pnb.siakad.user.domain.UserRole;
import lombok.RequiredArgsConstructor;

@UseCase
@RequiredArgsConstructor
public class PreRegisterUserUseCase {

  private final LoggerGateway logger;
  private final UserQueryGateway userQueryGateway;
  private final UserRepository userRepository;

  public UserProfile execute(String email, String role) {

    var userRole = UserRole.valueOf(role.toUpperCase());
    var userEmail = new UserEmail(email);

    logger.info("Pre-registering user with email: {} and role: {}", userEmail.value(), userRole.name());
    userQueryGateway.findByEmail(userEmail.value())
        .ifPresent(
            user -> {
              logger.warn("User with email {} is already exists.", user.email());
              throw new UserAlreadyExists();
            });

    logger.info("No existing user found with email {}, proceeding with pre-registration.", userEmail.value());
    var newUser = User.builder().email(userEmail).role(userRole).build();
    userRepository.save(newUser);

    return userQueryGateway.findByEmail(userEmail.value())
        .orElseThrow(() -> new UserRegistrationFailedException());

  }
}
