package id.ac.pnb.siakad.fabric.application.usecases;

import java.util.Base64;
import java.util.HexFormat;

import id.ac.pnb.siakad.fabric.application.dto.FabricWalletResponse;
import id.ac.pnb.siakad.fabric.application.dto.TransactionDto.TransactionSubmitResponse;
import id.ac.pnb.siakad.fabric.application.port.FabricTransactionGateway;
import id.ac.pnb.siakad.fabric.application.port.FabricWalletQueryGateway;
import id.ac.pnb.siakad.shared.application.UseCase;
import id.ac.pnb.siakad.user.application.dto.UserProfile;
import id.ac.pnb.siakad.user.application.port.UserQueryGateway;

@UseCase
public class SubmitSignedTransactionUseCase {

  private final UserQueryGateway userQueryGateway;
  private final FabricWalletQueryGateway fabricWalletQueryGateway;
  private final FabricTransactionGateway fabricTransactionGateway;

  public SubmitSignedTransactionUseCase(
      UserQueryGateway userQueryGateway,
      FabricWalletQueryGateway fabricWalletQueryGateway,
      FabricTransactionGateway fabricTransactionGateway) {
    this.userQueryGateway = userQueryGateway;
    this.fabricWalletQueryGateway = fabricWalletQueryGateway;
    this.fabricTransactionGateway = fabricTransactionGateway;
  }

  public TransactionSubmitResponse execute(
      String email,
      String unsignedTransactionBase64,
      String signatureHex) {

    UserProfile user = userQueryGateway.findByEmail(email)
        .orElseThrow(() -> new IllegalArgumentException("User profile not found for email: " + email));

    FabricWalletResponse wallet = fabricWalletQueryGateway.findWalletByUserId(user.id())
        .orElseThrow(() -> new IllegalStateException("No Fabric identity wallet enrolled for user: " + email));

    byte[] transactionBytes = Base64.getDecoder().decode(unsignedTransactionBase64);
    byte[] signatureBytes = HexFormat.of().parseHex(signatureHex);

    var submitted = fabricTransactionGateway.submitTransaction(
        wallet.certificatePem(),
        wallet.organizationId(),
        transactionBytes,
        signatureBytes
    );

    String payload = new String(submitted.resultPayload(), java.nio.charset.StandardCharsets.UTF_8);

    return new TransactionSubmitResponse(
        payload,
        Base64.getEncoder().encodeToString(submitted.commitBytes()),
        Base64.getEncoder().encodeToString(submitted.commitBytesForSigning()),
        submitted.transactionId()
    );
  }
}
