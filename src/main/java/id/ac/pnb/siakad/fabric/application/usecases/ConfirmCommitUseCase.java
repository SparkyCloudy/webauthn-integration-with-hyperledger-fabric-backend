package id.ac.pnb.siakad.fabric.application.usecases;

import java.util.Base64;
import java.util.HexFormat;

import id.ac.pnb.siakad.fabric.application.dto.FabricWalletResponse;
import id.ac.pnb.siakad.fabric.application.dto.TransactionDto.CommitStatusResponse;
import id.ac.pnb.siakad.fabric.application.port.FabricTransactionGateway;
import id.ac.pnb.siakad.fabric.application.port.FabricWalletQueryGateway;
import id.ac.pnb.siakad.shared.application.UseCase;
import id.ac.pnb.siakad.user.application.dto.UserProfile;
import id.ac.pnb.siakad.user.application.port.UserQueryGateway;

@UseCase
public class ConfirmCommitUseCase {

  private final UserQueryGateway userQueryGateway;
  private final FabricWalletQueryGateway fabricWalletQueryGateway;
  private final FabricTransactionGateway fabricTransactionGateway;

  public ConfirmCommitUseCase(
      UserQueryGateway userQueryGateway,
      FabricWalletQueryGateway fabricWalletQueryGateway,
      FabricTransactionGateway fabricTransactionGateway) {
    this.userQueryGateway = userQueryGateway;
    this.fabricWalletQueryGateway = fabricWalletQueryGateway;
    this.fabricTransactionGateway = fabricTransactionGateway;
  }

  public CommitStatusResponse execute(
      String email,
      String unsignedCommitBase64,
      String signatureHex) {

    UserProfile user = userQueryGateway.findByEmail(email)
        .orElseThrow(() -> new IllegalArgumentException("User profile not found for email: " + email));

    FabricWalletResponse wallet = fabricWalletQueryGateway.findWalletByUserId(user.id())
        .orElseThrow(() -> new IllegalStateException("No Fabric identity wallet enrolled for user: " + email));

    byte[] commitBytes = Base64.getDecoder().decode(unsignedCommitBase64);
    byte[] signatureBytes = HexFormat.of().parseHex(signatureHex);

    var result = fabricTransactionGateway.confirmCommit(
        wallet.certificatePem(),
        wallet.organizationId(),
        commitBytes,
        signatureBytes
    );

    return new CommitStatusResponse(
        result.successful(),
        result.code(),
        result.blockNumber(),
        result.transactionId()
    );
  }
}
