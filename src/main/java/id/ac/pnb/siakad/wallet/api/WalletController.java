package id.ac.pnb.siakad.wallet.api;

import id.ac.pnb.siakad.wallet.api.dto.WalletBackupRequest;
import id.ac.pnb.siakad.wallet.application.BackupWalletUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/wallet")
@RequiredArgsConstructor
@Slf4j
public class WalletController {

    private final BackupWalletUseCase backupWalletUseCase;

    @PostMapping("/backup")
    public ResponseEntity<?> backupWallet(@RequestBody WalletBackupRequest request, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }

        String username = authentication.getName();
        log.info("Received wallet backup request from user: {}", username);

        if (request.getCredentialId() == null || request.getEncPrivKey() == null ||
                request.getIv() == null || request.getCert() == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Missing backup data fields"));
        }

        try {
            backupWalletUseCase.execute(new BackupWalletUseCase.BackupWalletCommand(
                    username,
                    request.getCredentialId(),
                    request.getEncPrivKey(),
                    request.getIv(),
                    request.getCert()
            ));
            return ResponseEntity.ok(Map.of("message", "Wallet backup stored successfully."));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(404).body(Map.of("error", e.getMessage()));
        }
    }
}
