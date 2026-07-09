package id.ac.pnb.siakad.fabric.application.usecases;

import java.util.Base64;
import java.util.HexFormat;

import id.ac.pnb.siakad.fabric.application.dto.FabricWalletResponse;
import id.ac.pnb.siakad.fabric.application.dto.TransactionDto.EndorsementResponse;
import id.ac.pnb.siakad.fabric.application.port.FabricTransactionGateway;
import id.ac.pnb.siakad.fabric.application.port.FabricWalletQueryGateway;
import id.ac.pnb.siakad.shared.application.UseCase;
import id.ac.pnb.siakad.user.application.dto.UserProfile;
import id.ac.pnb.siakad.user.application.port.UserQueryGateway;

@UseCase
public class SubmitSignedProposalUseCase {

  private final UserQueryGateway userQueryGateway;
  private final FabricWalletQueryGateway fabricWalletQueryGateway;
  private final FabricTransactionGateway fabricTransactionGateway;

  public SubmitSignedProposalUseCase(
      UserQueryGateway userQueryGateway,
      FabricWalletQueryGateway fabricWalletQueryGateway,
      FabricTransactionGateway fabricTransactionGateway) {
    this.userQueryGateway = userQueryGateway;
    this.fabricWalletQueryGateway = fabricWalletQueryGateway;
    this.fabricTransactionGateway = fabricTransactionGateway;
  }

  public EndorsementResponse execute(
      String email,
      String unsignedProposalBase64,
      String signatureHex) {
      
    UserProfile user = userQueryGateway.findByEmail(email)
        .orElseThrow(() -> new IllegalArgumentException("User profile not found for email: " + email));

    FabricWalletResponse wallet = fabricWalletQueryGateway.findWalletByUserId(user.id())
        .orElseThrow(() -> new IllegalStateException("No Fabric identity wallet enrolled for user: " + email));

    byte[] proposalBytes = Base64.getDecoder().decode(unsignedProposalBase64);
    byte[] signatureBytes = HexFormat.of().parseHex(signatureHex);

    var preparedTx = fabricTransactionGateway.endorseProposal(
        wallet.certificatePem(),
        wallet.organizationId(),
        proposalBytes,
        signatureBytes
    );

    String base64Tx = Base64.getEncoder().encodeToString(preparedTx.transactionBytes());
    String base64TxForSigning = Base64.getEncoder().encodeToString(preparedTx.transactionBytesForSigning());
    String hexDigest = HexFormat.of().formatHex(preparedTx.digestSha256());

    return new EndorsementResponse(base64Tx, base64TxForSigning, hexDigest, preparedTx.transactionId());
  }
}
