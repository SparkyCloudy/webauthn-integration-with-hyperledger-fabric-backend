package id.ac.pnb.siakad.fabric.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public final class TransactionDto {

  private TransactionDto() {}

  public record ProposalPrepRequest(
      @NotBlank(message = "Transaction name is required")
      String transactionName,
      
      @NotNull(message = "Arguments cannot be null")
      String[] args
  ) {}

  public record ProposalPrepResponse(
      String unsignedProposalBase64,
      String proposalBytesForSigningBase64,
      String digestHex
  ) {}

  public record EndorsementRequest(
      @NotBlank(message = "Unsigned proposal bytes (Base64) is required")
      String unsignedProposalBase64,
      
      @NotBlank(message = "Proposal signature (Hex) is required")
      String signatureHex
  ) {}

  public record EndorsementResponse(
      String unsignedTransactionBase64,
      String transactionBytesForSigningBase64,
      String digestHex,
      String transactionId
  ) {}

  public record TransactionSubmitRequest(
      @NotBlank(message = "Unsigned transaction bytes (Base64) is required")
      String unsignedTransactionBase64,
      
      @NotBlank(message = "Transaction signature (Hex) is required")
      String signatureHex
  ) {}

  public record TransactionSubmitResponse(
      String payload,
      String unsignedCommitBase64,
      String commitBytesForSigningBase64,
      String transactionId
  ) {}

  public record CommitStatusRequest(
      @NotBlank(message = "Unsigned commit bytes (Base64) is required")
      String unsignedCommitBase64,

      @NotBlank(message = "Commit signature (Hex) is required")
      String signatureHex
  ) {}

  public record CommitStatusResponse(
      boolean successful,
      String code,
      long blockNumber,
      String transactionId
  ) {}
}
