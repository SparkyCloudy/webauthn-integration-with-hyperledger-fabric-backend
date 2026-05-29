# Hyperledger Fabric CA Registrar Credentials

This directory contains the administrative registrar cryptographic wallets (X.509 Certificate and Private Key) for each organization in the multi-organization Hyperledger Fabric network.

These credentials are used by the backend's gateway adapter to cryptographically sign administrative enrollment tokens when registering new blockchain identities on the respective CA servers.

## Directory Structure

Each organization must have its own subdirectory matching its configured `organizationId` (case-insensitive, matched via the configuration seeder):

```
registrars/
├── org1/
│   ├── cert.pem        <-- Organization 1 CA Registrar Certificate (X.509)
│   └── key.pem         <-- Organization 1 CA Registrar Private Key (PKCS#8 EC Private Key)
└── org2/
    ├── cert.pem        <-- Organization 2 CA Registrar Certificate (X.509)
    └── key.pem         <-- Organization 2 CA Registrar Private Key (PKCS#8 EC Private Key)
```

## Expected File Formats

1. **`cert.pem`**: The registrar's signed X.509 certificate in PEM format.
   * Format: Standard `-----BEGIN CERTIFICATE-----` and `-----END CERTIFICATE-----` envelope.
2. **`key.pem`**: The registrar's Elliptic Curve (EC) Private Key in PKCS#8 PEM format.
   * Format: Standard `-----BEGIN PRIVATE KEY-----` and `-----END PRIVATE KEY-----` envelope.

## ⚠️ Security Notice

These files contain highly sensitive administrative keys that grant full identity registration authority over your organization's Membership Service Provider (MSP).

* **NEVER** commit these files to Git or any version control system.
* This entire `registrars/` directory is automatically ignored via the project's root `.gitignore` file (except for this `README.md` instruction file).
* Keep these files secured in production, e.g., injected via volume mounts or secure secrets managers.
