# Cryptographic Keys Directory

This directory is intended for storing cryptographic keys, such as RSA public
and private keys (`.pem` files) used for JWT signing and verification, or other
security credentials required by the application.

## ⚠️ SECURITY WARNING ⚠️

**NEVER commit private keys or sensitive credentials to version control!**

- All `.pem` files or secret keys should be ignored via `.gitignore`.
- This directory should only contain public keys (if safe to expose) or this `README.md`.
- For local development, generate your own local key pairs and place them here.
  Ensure they match your `.gitignore` rules (e.g., `*.pem`).
- In production, keys should be injected securely via environment variables,
  secret managers (like AWS Secrets Manager, HashiCorp Vault), or mounted volumes,
  rather than being placed directly in the codebase.

## Generating Local JWT Keys

If you need to generate an RSA key pair for local development, you can use OpenSSL:

```bash
# Generate private key
openssl genrsa -out jwt-siakad.local-key.pem 2048

# Generate public key from private key
openssl rsa -in jwt-siakad.local-key.pem -pubout -out jwt-siakad.local-pub.pem
```
