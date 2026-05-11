package id.ac.pnb.siakad.wallet.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

@Getter
@AllArgsConstructor
public class FabricWalletBackup {
    private UUID id;
    private String credentialId;
    private String encPrivKey;
    private String iv;
    private String cert;
}
