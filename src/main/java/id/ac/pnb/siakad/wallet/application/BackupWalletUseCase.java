package id.ac.pnb.siakad.wallet.application;

import id.ac.pnb.siakad.user.application.port.UserRepositoryPort;
import id.ac.pnb.siakad.user.domain.User;
import id.ac.pnb.siakad.wallet.domain.FabricWalletBackup;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BackupWalletUseCase {

    private final UserRepositoryPort userRepositoryPort;

    public record BackupWalletCommand(String username, String credentialId, String encPrivKey, String iv, String cert) {}

    @Transactional
    public void execute(BackupWalletCommand command) {
        User user = userRepositoryPort.findByUsername(command.username())
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + command.username()));

        FabricWalletBackup backup = new FabricWalletBackup(
                null,
                command.credentialId(),
                command.encPrivKey(),
                command.iv(),
                command.cert()
        );

        user.addWalletBackup(backup);
        userRepositoryPort.save(user);
    }
}
