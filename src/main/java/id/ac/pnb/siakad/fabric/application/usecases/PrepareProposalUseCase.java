package id.ac.pnb.siakad.fabric.application.usecases;

import java.util.HexFormat;

import id.ac.pnb.siakad.fabric.application.dto.FabricWalletResponse;
import id.ac.pnb.siakad.fabric.application.dto.TransactionDto.ProposalPrepResponse;
import id.ac.pnb.siakad.fabric.application.port.FabricTransactionGateway;
import id.ac.pnb.siakad.fabric.application.port.FabricWalletQueryGateway;
import id.ac.pnb.siakad.shared.application.UseCase;
import id.ac.pnb.siakad.user.application.dto.UserProfile;
import id.ac.pnb.siakad.user.application.port.UserQueryGateway;

@UseCase
public class PrepareProposalUseCase {

  private final UserQueryGateway userQueryGateway;
  private final FabricWalletQueryGateway fabricWalletQueryGateway;
  private final FabricTransactionGateway fabricTransactionGateway;

  public PrepareProposalUseCase(
      UserQueryGateway userQueryGateway,
      FabricWalletQueryGateway fabricWalletQueryGateway,
      FabricTransactionGateway fabricTransactionGateway) {
    this.userQueryGateway = userQueryGateway;
    this.fabricWalletQueryGateway = fabricWalletQueryGateway;
    this.fabricTransactionGateway = fabricTransactionGateway;
  }

  public ProposalPrepResponse execute(String email, String transactionName, String[] args) {
    UserProfile user = userQueryGateway.findByEmail(email)
        .orElseThrow(() -> new IllegalArgumentException("User profile not found for email: " + email));

    FabricWalletResponse wallet = fabricWalletQueryGateway.findWalletByUserId(user.id())
        .orElseThrow(() -> new IllegalStateException("No Fabric identity wallet enrolled for user: " + email));

    var prepared = fabricTransactionGateway.prepareProposal(transactionName, args, wallet.certificatePem(), wallet.organizationId());

    String base64Proposal = java.util.Base64.getEncoder().encodeToString(prepared.proposalBytes());
    String base64ProposalForSigning = java.util.Base64.getEncoder().encodeToString(prepared.proposalBytesForSigning());
    String hexDigest = HexFormat.of().formatHex(prepared.digestSha256());

    return new ProposalPrepResponse(base64Proposal, base64ProposalForSigning, hexDigest);
  }
}
