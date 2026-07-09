const fs = require('fs');
const crypto = require('crypto');

try {
  const certPem = fs.readFileSync('debug_keys/certificate.pem', 'utf8');
  const proposalBytes = fs.readFileSync('debug_keys/proposal.bin');
  const signatureBytes = fs.readFileSync('debug_keys/signature.bin');

  console.log("Proposal bytes length:", proposalBytes.length);
  console.log("Signature bytes length:", signatureBytes.length);

  // Compute SHA-256 hash of proposalBytes to inspect it
  const hash = crypto.createHash('sha256').update(proposalBytes).digest('hex');
  console.log("Node.js computed SHA-256 digest:", hash);

  const verified = crypto.verify(
    "sha256",
    proposalBytes,
    certPem,
    signatureBytes
  );

  console.log("Node.js crypto.verify Result:", verified);
} catch (e) {
  console.error("Error during verification:", e);
}
