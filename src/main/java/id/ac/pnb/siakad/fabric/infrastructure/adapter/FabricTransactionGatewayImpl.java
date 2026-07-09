package id.ac.pnb.siakad.fabric.infrastructure.adapter;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.hyperledger.fabric.client.Commit;
import org.hyperledger.fabric.client.Contract;
import org.hyperledger.fabric.client.Gateway;
import org.hyperledger.fabric.client.GatewayException;
import org.hyperledger.fabric.client.Network;
import org.hyperledger.fabric.client.Proposal;
import org.hyperledger.fabric.client.Status;
import org.hyperledger.fabric.client.SubmittedTransaction;
import org.hyperledger.fabric.client.Transaction;
import org.hyperledger.fabric.protos.gateway.ErrorDetail;
import org.springframework.stereotype.Component;

import id.ac.pnb.siakad.fabric.application.exceptions.FabricTransactionException;
import id.ac.pnb.siakad.fabric.application.port.FabricTransactionGateway;
import id.ac.pnb.siakad.fabric.infrastructure.config.FabricGatewayProperties;
import id.ac.pnb.siakad.shared.application.port.LoggerGateway;

@Component
public class FabricTransactionGatewayImpl implements FabricTransactionGateway {

  private final FabricGatewayConnectionManager connectionManager;
  private final FabricGatewayProperties properties;
  private final LoggerGateway log;

  public FabricTransactionGatewayImpl(
      FabricGatewayConnectionManager connectionManager,
      FabricGatewayProperties properties,
      LoggerGateway log) {
    this.connectionManager = connectionManager;
    this.properties = properties;
    this.log = log;
  }

  @Override
  public PreparedProposal prepareProposal(String transactionName, String[] args, String userCertPem, String mspId) {
    String resolvedMspId = resolveMspId(mspId);
    log.info("Preparing transaction proposal: {} for user cert and MSP {}", transactionName, resolvedMspId);
    try (Gateway gateway = connectionManager.connectGateway(userCertPem, resolvedMspId)) {
      Network network = gateway.getNetwork(properties.getChannel());
      Contract contract = network.getContract(properties.getChaincode());

      Proposal proposal = contract.newProposal(transactionName)
          .addArguments(args)
          .build();

      byte[] gatewayBytes = proposal.getBytes();

      // Gateway uses Hash.NONE, so getDigest() returns the raw inner Proposal
      // bytes the peer verifies against (NOT the full ProposedTransaction wrapper).
      // The client hashes (SHA-256) and signs these offline.
      byte[] proposalBytesForSigning = proposal.getDigest();

      return new PreparedProposal(gatewayBytes, proposalBytesForSigning, proposalBytesForSigning);
    } catch (Exception e) {
      log.error("Failed to prepare proposal for transaction '{}' (MSP {}): {}", transactionName, resolvedMspId, e.getMessage(), e);
      throw new RuntimeException("Failed to prepare proposal: " + e.getMessage(), e);
    }
  }

  @Override
  public PreparedTransaction endorseProposal(String userCertPem, String mspId, byte[] proposalBytes, byte[] proposalSignature) {
    String resolvedMspId = resolveMspId(mspId);
    log.info("Submitting signed proposal for endorsement under MSP {}...", resolvedMspId);
    try (Gateway gateway = connectionManager.connectGateway(userCertPem, resolvedMspId)) {
      Proposal signedProposal = gateway.newSignedProposal(proposalBytes, proposalSignature);

      Transaction transaction = signedProposal.endorse();

      byte[] gatewayTxBytes = transaction.getBytes();

      // Hash.NONE -> getDigest() is the raw inner Envelope.payload, which is what
      // the orderer/peers verify the transaction signature against.
      byte[] txBytesForSigning = transaction.getDigest();

      return new PreparedTransaction(
          gatewayTxBytes,
          txBytesForSigning,
          transaction.getTransactionId(),
          txBytesForSigning
      );
    } catch (GatewayException ge) {
      String chaincodeError = extractChaincodeError(ge);
      log.error("Endorsement rejected by network for MSP {}: {}", resolvedMspId, chaincodeError, ge);
      throw new FabricTransactionException("Endorsement rejected: " + chaincodeError, List.of(chaincodeError));
    } catch (Exception e) {
      log.error("Failed to endorse proposal for MSP {}: {}", resolvedMspId, e.getMessage(), e);
      throw new RuntimeException("Endorsement failed: " + e.getMessage(), e);
    }
  }

  @Override
  public SubmittedResult submitTransaction(String userCertPem, String mspId, byte[] transactionBytes, byte[] transactionSignature) {
    String resolvedMspId = resolveMspId(mspId);
    log.info("Submitting signed transaction to the orderer under MSP {}...", resolvedMspId);
    try (Gateway gateway = connectionManager.connectGateway(userCertPem, resolvedMspId)) {
      Transaction signedTransaction = gateway.newSignedTransaction(transactionBytes, transactionSignature);

      // Async submit: deliver the signed envelope to the orderer WITHOUT waiting
      // for commit. The blocking submit() would force the SDK to locally sign a
      // commit-status request -> "No signing implementation supplied" in offline
      // mode. Commit is confirmed separately, client-signed, via confirmCommit().
      SubmittedTransaction submitted = signedTransaction.submitAsync();

      String result = new String(submitted.getResult(), StandardCharsets.UTF_8);
      log.info("Transaction {} delivered to orderer under MSP {}. Result length: {}",
          submitted.getTransactionId(), resolvedMspId, result.length());

      return new SubmittedResult(
          submitted.getResult(),
          submitted.getBytes(),       // serialized commit, for newSignedCommit reconstruction
          submitted.getDigest(),      // commit-status request digest (raw, Hash.NONE) to sign
          submitted.getTransactionId());
    } catch (GatewayException ge) {
      String chaincodeError = extractChaincodeError(ge);
      log.error("Transaction submission rejected by network for MSP {}: {}", resolvedMspId, chaincodeError, ge);
      throw new FabricTransactionException("Transaction submission rejected: " + chaincodeError, List.of(chaincodeError));
    } catch (Exception e) {
      log.error("Transaction submission failed for MSP {}: {}", resolvedMspId, e.getMessage(), e);
      throw new RuntimeException("Transaction submission failed: " + e.getMessage(), e);
    }
  }

  @Override
  public CommitStatusResult confirmCommit(String userCertPem, String mspId, byte[] commitBytes, byte[] commitSignature) {
    String resolvedMspId = resolveMspId(mspId);
    log.info("Confirming commit status under MSP {}...", resolvedMspId);
    try (Gateway gateway = connectionManager.connectGateway(userCertPem, resolvedMspId)) {
      Commit signedCommit = gateway.newSignedCommit(commitBytes, commitSignature);

      Status status = signedCommit.getStatus();

      log.info("Commit status for tx {} under MSP {}: code={} block={} successful={}",
          status.getTransactionId(), resolvedMspId, status.getCode(), status.getBlockNumber(), status.isSuccessful());

      return new CommitStatusResult(
          status.isSuccessful(),
          status.getCode().name(),
          status.getBlockNumber(),
          status.getTransactionId());
    } catch (GatewayException ge) {
      String chaincodeError = extractChaincodeError(ge);
      log.error("Commit status check rejected by network for MSP {}: {}", resolvedMspId, chaincodeError, ge);
      throw new FabricTransactionException("Commit status check failed: " + chaincodeError, List.of(chaincodeError));
    } catch (Exception e) {
      log.error("Commit status check failed for MSP {}: {}", resolvedMspId, e.getMessage(), e);
      throw new RuntimeException("Commit status check failed: " + e.getMessage(), e);
    }
  }

  /**
   * Extracts the human-readable failure reason from a Fabric GatewayException. The actual
   * chaincode/endorser message (e.g. "Asset asset1 does not exist") is carried in the
   * per-endorser {@link ErrorDetail} entries, not the generic top-level gRPC message.
   */
  private String extractChaincodeError(GatewayException ge) {
    List<ErrorDetail> details = ge.getDetails();
    if (details != null && !details.isEmpty()) {
      StringBuilder sb = new StringBuilder();
      for (ErrorDetail detail : details) {
        String message = detail.getMessage();
        if (message == null || message.isBlank()) {
          continue;
        }
        // Strip the technical "chaincode response 500, " prefix for readability.
        message = message.replaceFirst("^chaincode response \\d+, ", "");
        if (sb.length() > 0) {
          sb.append("; ");
        }
        sb.append(message);
      }
      if (sb.length() > 0) {
        return sb.toString();
      }
    }
    io.grpc.Status grpcStatus = ge.getStatus();
    if (grpcStatus != null && grpcStatus.getDescription() != null && !grpcStatus.getDescription().isBlank()) {
      return grpcStatus.getDescription();
    }
    return ge.getMessage();
  }

  private String resolveMspId(String orgId) {
    if (orgId == null) {
      return null;
    }
    String trimmed = orgId.trim();
    String normalized = trimmed.toUpperCase();
    
    // Check if it already has the MSP suffix
    if (normalized.endsWith("MSP")) {
      if (normalized.equals("JTIMSP")) {
        return "JurusanTIMSP";
      }
      return trimmed;
    }
    
    return switch (normalized) {
      case "JTI", "JURUSANTI" -> "JurusanTIMSP";
      case "BAAK" -> "BAAKMSP";
      case "BAUK" -> "BAUKMSP";
      case "PUSAT" -> "PusatMSP";
      case "PUSKOM" -> "PuskomOrdererMSP";
      default -> trimmed + "MSP";
    };
  }
}
