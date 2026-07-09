package id.ac.pnb.siakad.fabric.application.port;

public interface FabricTransactionGateway {

  /**
   * Prepares a transaction proposal. Returns the serialized gateway proposal (for later
   * reconstruction) plus the digest the client must sign. With the Gateway configured using
   * Hash.NONE, the "digest" is the raw inner Proposal bytes the peer verifies against.
   */
  PreparedProposal prepareProposal(String transactionName, String[] args, String userCertPem, String mspId);

  /**
   * Submits a signed proposal to peers for endorsement and prepares the transaction. Returns the
   * serialized transaction (for reconstruction) plus the digest (raw inner Envelope.payload) the
   * client must sign.
   */
  PreparedTransaction endorseProposal(String userCertPem, String mspId, byte[] proposalBytes, byte[] proposalSignature);

  /**
   * Submits a signed transaction to the orderer asynchronously. Does NOT wait for commit (that
   * would force a local commit-status signature, which is unavailable in offline mode). Returns the
   * chaincode result, the serialized commit (for reconstruction) and the commit-status digest the
   * client must sign to confirm the commit via {@link #confirmCommit}.
   */
  SubmittedResult submitTransaction(String userCertPem, String mspId, byte[] transactionBytes, byte[] transactionSignature);

  /**
   * Confirms the on-ledger commit status of a previously submitted transaction using the client's
   * offline signature over the commit-status request digest.
   */
  CommitStatusResult confirmCommit(String userCertPem, String mspId, byte[] commitBytes, byte[] commitSignature);

  // --- Core Domain DTOs nested inside the port boundary ---

  record PreparedProposal(byte[] proposalBytes, byte[] digestSha256, byte[] proposalBytesForSigning) {}

  record PreparedTransaction(byte[] transactionBytes, byte[] digestSha256, String transactionId, byte[] transactionBytesForSigning) {}

  record SubmittedResult(byte[] resultPayload, byte[] commitBytes, byte[] commitBytesForSigning, String transactionId) {}

  record CommitStatusResult(boolean successful, String code, long blockNumber, String transactionId) {}
}
