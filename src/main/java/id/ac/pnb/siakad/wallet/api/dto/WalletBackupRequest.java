package id.ac.pnb.siakad.wallet.api.dto;

import lombok.Data;

@Data
public class WalletBackupRequest {
    private String credentialId;
    private String encPrivKey;
    private String iv;
    private String cert;
}
