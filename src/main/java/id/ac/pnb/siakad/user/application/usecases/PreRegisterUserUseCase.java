package id.ac.pnb.siakad.user.application.usecases;

import id.ac.pnb.siakad.shared.application.UseCase;
import id.ac.pnb.siakad.shared.application.port.EventPublisher;
import id.ac.pnb.siakad.shared.application.port.LoggerGateway;
import id.ac.pnb.siakad.shared.application.port.PersistenceGateway;
import id.ac.pnb.siakad.user.application.dto.UserProfile;
import id.ac.pnb.siakad.user.application.dto.UserPreRegisteredEvent;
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
  private final EventPublisher eventPublisher;
  private final PersistenceGateway persistenceGateway;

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

    return persistenceGateway.doInTransaction(() -> {
      var newUser = User.builder().email(userEmail).role(userRole).build();
      userRepository.save(newUser);

      var userProfile = userQueryGateway.findByEmail(userEmail.value())
          .orElseThrow(() -> new UserRegistrationFailedException());

      logger.info("Publishing UserPreRegisteredEvent for successfully registered user: {}", userProfile.email());
      eventPublisher.publish(new UserPreRegisteredEvent(userProfile.email(), userProfile.role()));

      return userProfile;
    });
  }
}
