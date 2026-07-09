package id.ac.pnb.siakad.fabric.api;

import java.security.Principal;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import id.ac.pnb.siakad.fabric.api.dto.EnrollRequest;
import id.ac.pnb.siakad.fabric.api.dto.PreRegisterRequest;
import id.ac.pnb.siakad.fabric.application.dto.FabricRegistrationResponse;
import id.ac.pnb.siakad.fabric.application.dto.FabricWalletResponse;
import id.ac.pnb.siakad.fabric.application.dto.TransactionDto.*;
import id.ac.pnb.siakad.fabric.application.port.FabricWalletQueryGateway;
import id.ac.pnb.siakad.fabric.application.usecases.*;
import id.ac.pnb.siakad.fabric.domain.model.FabricIdentity;
import id.ac.pnb.siakad.fabric.domain.model.FabricRegistration;
import id.ac.pnb.siakad.shared.api.dto.ApiResponse;
import id.ac.pnb.siakad.shared.application.port.LoggerGateway;
import id.ac.pnb.siakad.user.application.dto.UserProfile;
import id.ac.pnb.siakad.user.application.port.UserQueryGateway;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import tools.jackson.databind.ObjectMapper;

@RestController
@RequestMapping("/api/fabric")
@RequiredArgsConstructor
@Validated
public class FabricController {

  private final PreRegisterFabricIdentityUseCase preRegisterUseCase;
  private final ResendFabricEnrollmentEmailUseCase resendEmailUseCase;
  private final EnrollFabricIdentityUseCase enrollUseCase;
  private final PrepareProposalUseCase prepareProposalUseCase;
  private final SubmitSignedProposalUseCase submitSignedProposalUseCase;
  private final SubmitSignedTransactionUseCase submitSignedTransactionUseCase;
  private final ConfirmCommitUseCase confirmCommitUseCase;

  private final LoggerGateway loggerGateway;
  private final FabricWalletQueryGateway fabricWalletQueryGateway;
  private final UserQueryGateway userQueryGateway;
  private final ObjectMapper objectMapper;

  @PostMapping("/register")
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<ApiResponse<FabricRegistrationResponse>> preRegister(
      @Valid @RequestBody PreRegisterRequest request) {
    loggerGateway.info("Admin pre-registering Fabric identity for: {}", request.email());

    FabricRegistration result = preRegisterUseCase.execute(request.email(), request.role());

    FabricRegistrationResponse data = new FabricRegistrationResponse(
        result.getId(), result.getEnrollmentId(), result.getStatus());

    var response = new ApiResponse<>("Fabric registration initialized successfully", data);
    return ResponseEntity.ok(response);
  }

  @PostMapping("/registrations/{registrationId}/resend-email")
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<ApiResponse<FabricRegistrationResponse>> resendEmail(
      @PathVariable UUID registrationId) {
    loggerGateway.info("Admin re-triggering outbox email dispatch for registration: {}", registrationId);

    FabricRegistration result = resendEmailUseCase.execute(registrationId);

    FabricRegistrationResponse data = new FabricRegistrationResponse(
        result.getId(), result.getEnrollmentId(), result.getStatus());

    var response = new ApiResponse<>("Enrollment email dispatch re-triggered successfully", data);
    return ResponseEntity.ok(response);
  }

  // TODO: Future multi-device wallet support:
  // To allow adding backup passkeys to an existing wallet, add an endpoint like
  // POST /wallet/bind-credential to allow uploading a new DEK encrypted under a new device's KEK.
  @PostMapping("/enroll")
  public ResponseEntity<ApiResponse<FabricWalletResponse>> enroll(
      Principal principal,
      @Valid @RequestBody EnrollRequest request) {
    loggerGateway.info("User completing biometrics-bound Fabric enrollment: {}", request.enrollmentId());

    try {
      // Serialize client encrypted data to JSON strings for database storage
      String privateKeyJson = objectMapper.writeValueAsString(request.encryptedPrivateKey());
      String dekJson = objectMapper.writeValueAsString(request.encryptedDek());

      FabricIdentity result = enrollUseCase.execute(
          principal.getName(),
          request.enrollmentId(),
          request.enrollmentSecret(),
          request.publicKeyPem(),
          request.certificateSigningRequest(),
          privateKeyJson,
          dekJson,
          request.webauthnCredentialId());

      FabricWalletResponse data = new FabricWalletResponse(
          result.getId(),
          result.getEnrollmentId(),
          result.getOrganizationId(),
          result.getX509Certificate(),
          request.encryptedPrivateKey(),
          request.encryptedDek(),
          result.getWebauthnCredentialId());

      var response = new ApiResponse<>("Fabric identity enrollment completed successfully", data);
      return ResponseEntity.ok(response);

    } catch (Exception e) {
      loggerGateway.error("Failed during enrollment execution: {}", e.getMessage());
      throw new RuntimeException("Enrollment transaction aborted: " + e.getMessage(), e);
    }
  }

  @GetMapping("/wallet")
  public ResponseEntity<ApiResponse<FabricWalletResponse>> getWallet(Principal principal) {
    loggerGateway.info("Fetching E2E encrypted Fabric identity wallet for user: {}", principal.getName());

    UserProfile user = userQueryGateway.findByEmail(principal.getName())
        .orElseThrow(() -> new RuntimeException("User profile not found."));

    FabricWalletResponse wallet = fabricWalletQueryGateway.findWalletByUserId(user.id())
        .orElseThrow(() -> new RuntimeException("No Fabric identity wallet enrolled for this account."));

    var response = new ApiResponse<>("Fabric wallet retrieved successfully", wallet);
    return ResponseEntity.ok(response);
  }

  @PostMapping("/transactions/prepare-proposal")
  public ResponseEntity<ApiResponse<ProposalPrepResponse>> prepareProposal(
      Principal principal,
      @Valid @RequestBody ProposalPrepRequest request) {
    loggerGateway.info("User {} requesting transaction proposal prep for: {}", principal.getName(), request.transactionName());
    
    ProposalPrepResponse data = prepareProposalUseCase.execute(
        principal.getName(), request.transactionName(), request.args());
        
    var response = new ApiResponse<>("Proposal prepared successfully", data);
    return ResponseEntity.ok(response);
  }

  @PostMapping("/transactions/endorse")
  public ResponseEntity<ApiResponse<EndorsementResponse>> endorseProposal(
      Principal principal,
      @Valid @RequestBody EndorsementRequest request) {
    loggerGateway.info("User {} submitting signed proposal for endorsement", principal.getName());
    
    EndorsementResponse data = submitSignedProposalUseCase.execute(
        principal.getName(), request.unsignedProposalBase64(), request.signatureHex());
        
    var response = new ApiResponse<>("Proposal endorsed and transaction prepared successfully", data);
    return ResponseEntity.ok(response);
  }

  @PostMapping("/transactions/submit")
  public ResponseEntity<ApiResponse<TransactionSubmitResponse>> submitTransaction(
      Principal principal,
      @Valid @RequestBody TransactionSubmitRequest request) {
    loggerGateway.info("User {} submitting signed transaction for commit", principal.getName());
    
    TransactionSubmitResponse data = submitSignedTransactionUseCase.execute(
        principal.getName(), request.unsignedTransactionBase64(), request.signatureHex());
        
    var response = new ApiResponse<>("Transaction delivered to orderer; sign the commit digest to confirm", data);
    return ResponseEntity.ok(response);
  }

  @PostMapping("/transactions/commit-status")
  public ResponseEntity<ApiResponse<CommitStatusResponse>> commitStatus(
      Principal principal,
      @Valid @RequestBody CommitStatusRequest request) {
    loggerGateway.info("User {} confirming on-ledger commit status", principal.getName());

    CommitStatusResponse data = confirmCommitUseCase.execute(
        principal.getName(), request.unsignedCommitBase64(), request.signatureHex());

    var response = new ApiResponse<>("Commit status retrieved successfully", data);
    return ResponseEntity.ok(response);
  }
}
