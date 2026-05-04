package id.ac.pnb.siakad.admin.application;

import java.security.SecureRandom;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import id.ac.pnb.siakad.admin.application.port.EmailServicePort;
import id.ac.pnb.siakad.admin.application.port.FabricCaGateway;
import id.ac.pnb.siakad.user.application.port.UserRepositoryPort;
import id.ac.pnb.siakad.user.domain.User;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RegisterLecturerUseCase {

  private final UserRepositoryPort userRepositoryPort;
  private final FabricCaGateway fabricCaGateway;
  private final EmailServicePort emailServicePort;
  private final SecureRandom secureRandom = new SecureRandom();

  public record RegisterLecturerCommand(String nip, String name, String role, String email) {
  }

  @Transactional
  public void execute(RegisterLecturerCommand command) {
    // 1. Create a new User in the database
    if (userRepositoryPort.findByUsername(command.nip()).isPresent()) {
      throw new IllegalArgumentException("User with username/NIP " + command.nip() + " already exists");
    }

    byte[] userHandle = new byte[64];
    secureRandom.nextBytes(userHandle);

    User newUser = User.create(command.nip(), command.name(), userHandle);
    userRepositoryPort.save(newUser);

    // 2. Register the user with Fabric CA
    String enrollmentSecret = fabricCaGateway.registerUser(command.nip(), command.role());

    // 3. Send email to the user with enrollment credentials
    emailServicePort.sendEnrollmentCredentials(command.email(), command.nip(), enrollmentSecret);
  }
}
