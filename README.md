# WebAuthn Integration with Hyperledger Fabric — Backend

[![License](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](https://opensource.org/licenses/Apache-2.0)
[![DOI](https://img.shields.io/badge/DOI-10.46880%2Fjmika.Vol10No2.pp607--621-007ec6)](https://doi.org/10.46880/jmika.Vol10No2.pp607-621)
[![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)](https://openjdk.org/projects/jdk/21/)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.0.5-6DB33F?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Hyperledger Fabric](https://img.shields.io/badge/Hyperledger_Fabric-2.5-2F3134)](https://hyperledger-fabric.readthedocs.io/)

Backend service for the research prototype implementing **non-custodial X.509/ECDSA key management and client-side offline transaction signing on Hyperledger Fabric** using the **WebAuthn Pseudo-Random Function (PRF)** extension and **AES-256-GCM envelope encryption**.

---

## Research Context & Companion Repositories

This repository is the server-side artifact accompanying the research article published in ***METHOMIKA: Jurnal Manajemen Informatika & Komputerisasi Akuntansi* (Vol. 10, No. 2, pp. 607–621, 2026)**:

- **Paper:** [*Pemanfaatan Ekstensi PRF WebAuthn untuk Pembungkusan Kunci Privat Sisi Klien pada Penandatanganan Transaksi Offline Hyperledger Fabric: Purwarupa dan Evaluasi Kelayakan*](https://doi.org/10.46880/jmika.Vol10No2.pp607-621)
- **Companion Frontend Repository (Flutter Web + Web Crypto API):** [SparkyCloudy/webauthn_integration_with_hyperledger_fabric_frontend](https://github.com/SparkyCloudy/webauthn_integration_with_hyperledger_fabric_frontend)
- **Target Blockchain Network & Chaincode:** Hyperledger Fabric `2.5.x` + Fabric CA `1.5.x` running the reference `asset-transfer-basic` chaincode from [`hyperledger/fabric-samples`](https://github.com/hyperledger/fabric-samples).

> **Research Prototype Disclaimer:**  
> This software is a **proof-of-concept (PoC)** built to evaluate functional feasibility, WebAuthn PRF authenticator compatibility, and client-side cryptographic overhead. In this work, *non-custodial* specifically means the application server **never receives, processes, or stores plaintext Fabric ECDSA private keys**—only AES-256-GCM ciphertexts (`encrypted_private_key`, `encrypted_dek`) and X.509 certificates. It has not undergone a formal security audit and does not mitigate client-side memory extraction or compromised frontend delivery (see the STRIDE threat analysis in the paper).

---

## System Architecture & Cryptographic Role

Unlike custodial Fabric backends that hold user private keys on the server, this backend acts strictly as an **encrypted wallet store, Fabric CA registrar relay, and offline-signing coordinator**:

```mermaid
sequenceDiagram
    participant C as Browser Client (WebAuthn PRF + Web Crypto)
    participant B as Spring Boot Backend
    participant DB as MySQL 8.0
    participant CA as Hyperledger Fabric CA
    participant F as Fabric Peer & Orderer (Gateway SDK)

    Note over C,CA: 1. Non-Custodial Identity Enrollment
    C->>C: Generate ECDSA P-256 keypair & CSR
    C->>C: Encrypt PKCS#8 key with DEK (AES-256-GCM)<br/>Wrap DEK with PRF-derived KEK (HKDF-SHA256)
    C->>B: POST /api/fabric/enroll (CSR + ciphertexts + credentialId)
    B->>CA: Enroll CSR using pre-registered secret
    CA-->>B: Signed X.509 Certificate
    B->>DB: Persist X.509 cert + encrypted_private_key + encrypted_dek
    B-->>C: Enrolled wallet metadata

    Note over C,F: 2. Client-Side Offline Transaction Signing
    C->>B: GET /api/fabric/wallet & POST /transactions/prepare-proposal
    B-->>C: Encrypted wallet + Unsigned Proposal & Digest
    C->>C: WebAuthn PRF assertion -> derive KEK -> unwrap DEK -> decrypt ECDSA key
    C->>B: POST /transactions/endorse (Proposal signature)
    B->>F: Endorse signed proposal
    F-->>B: Endorsed unsigned transaction
    B-->>C: Unsigned Transaction & Digest
    C->>B: POST /transactions/submit (Transaction signature)
    B->>F: Submit signed transaction to Orderer
    B-->>C: Unsigned Commit Status request & Digest
    C->>B: POST /transactions/commit-status (Commit signature)
    B->>F: Verify ledger commit status
    F-->>B: Block number & VALID status
    B-->>C: Commit confirmation
```

### Key Responsibilities
- **WebAuthn Ceremony & Passkey Management (`auth` module):** Handles FIDO2/WebAuthn passkey registration and authentication (`user-verification: required`, `require-prf: true`), AAGUID authenticator resolution, Google OAuth2 bootstrap login, and RSA-signed JWT session management.
- **Fabric CA Enrollment Relay (`fabric` module):** Pre-registers enrollment credentials and forwards client-generated PKCS#10 CSRs to Fabric CA without ever touching the corresponding private key.
- **Encrypted Key Vault (`fabric_identities` table):** Stores `x509_certificate`, `encrypted_private_key` (ciphertext + IV + GCM auth tag), `encrypted_dek`, and `webauthn_credential_id`.
- **3-Step Fabric Offline Signing (`FabricGateway` SDK `1.11.0`):** Constructs unsigned proposals, transactions, and commit-status requests on behalf of the user's X.509 identity while delegating all ECDSA P-256 signatures to the browser.

---

## Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Language & Runtime** | Java 21 |
| **Framework** | Spring Boot 4.0.5, Spring Modulith 2.0.6 |
| **Authentication & WebAuthn** | Spring Security, Spring Security WebAuthn (`com.webauthn4j`), JJWT `0.12.5` |
| **Blockchain Integration** | Hyperledger Fabric Gateway SDK `1.11.0`, gRPC `1.78.0`, BouncyCastle `1.78.1` |
| **Persistence & Migration** | Spring Data JPA (Hibernate), MySQL 8.0, Liquibase (`ddl-auto: validate`) |
| **Mapping & Boilerplate** | MapStruct `1.6.3`, Lombok |
| **API Documentation** | SpringDoc OpenAPI 3 (`/swagger-ui.html`) |

---

## Project Structure

The codebase follows a **Modular Monolith** design with **Pragmatic Clean Architecture**, **Domain-Driven Design (DDD)**, and **light CQRS**. Cross-module communication is restricted to public `application/port/*Gateway` interfaces with zero cross-module JPA entity or repository leakage.

```text
src/main/java/id/ac/pnb/siakad/
├── auth/                    # WebAuthn passkeys, Google OAuth2 bootstrap, JWT sessions
│   ├── api/                 # REST controllers (/api/auth/*, /api/me/passkeys/*)
│   ├── application/         # Pure Java @UseCase orchestrators & port gateways
│   ├── domain/              # Pure Java aggregates & repository contracts
│   └── infrastructure/      # JPA entities, Spring Security WebAuthn & JWT adapters
├── fabric/                  # Non-custodial Fabric CA enrollment & offline signing
│   ├── api/                 # FabricController (/api/fabric/*)
│   ├── application/         # Enrollment, proposal, endorse, submit, commit UseCases
│   ├── domain/              # FabricIdentity, FabricRegistration, Outbox aggregates
│   └── infrastructure/      # Fabric CA client, Fabric Gateway manager, JPA adapters
├── user/                    # User aggregate, roles, and UserQueryGateway read port
└── shared/                  # Shared @UseCase scanning, exceptions, OpenAPI & security config
```

---

## Prerequisites

1. **Java 21** (JDK 21) and **Docker / Docker Compose**.
2. **Hyperledger Fabric Local Network (`2.5.x`) & Fabric CA (`1.5.x`):**
   - Deployed with the `asset-transfer-basic` chaincode (default channel `mychannel`, chaincode name `basic`).
   - Accessible over an external Docker network (default `siakad_network`) if running via Docker Compose, along with TLS peer bundle and Gateway client TLS credentials.
3. **Secure Origin (HTTPS or `localhost`):**
   - Browser WebAuthn + PRF requires a secure context (`https://...` with local `mkcert` certificates or `http://localhost`).

---

## Configuration & Local Setup

### 1. Generate Local RSA Keys for JWT Signing

Generate an RSA key pair under `src/main/resources/keys/` (ignored by Git; see [`src/main/resources/keys/README.md`](src/main/resources/keys/README.md)):

```bash
openssl genrsa -out src/main/resources/keys/jwt-siakad.local-key.pem 2048
openssl rsa -in src/main/resources/keys/jwt-siakad.local-key.pem -pubout -out src/main/resources/certs/jwt-siakad.local.pem
```

### 2. Configure `.env`

Create a `.env` file in the project root:

```dotenv
# Server & WebAuthn Relying Party
BACKEND_PORT=8080
FRONTEND_URL=https://siakad.local.org:5151
WEBAUTHN_RP_ID=siakad.local.org
BACKEND_SSL_ENABLED=true
BACKEND_SSL_KEYSTORE=classpath:certs/siakad.local.org.p12
BACKEND_SSL_KEYSTORE_PASSWORD=changeit

# MySQL 8.0 Database
DATABASE_ROOT_PASSWORD=change_me_root
BACKEND_DATABASE_NAME=siakad_db
BACKEND_DATABASE_USER=siakad_user
BACKEND_DATABASE_PASSWORD=change_me_user
BACKEND_DATABASE_PORT=3306
BACKEND_DATABASE_URL=jdbc:mysql://localhost:3306/siakad_db

# JWT & Google OAuth2
GOOGLE_CLIENT_ID=your-google-oauth-client-id.apps.googleusercontent.com
BACKEND_JWT_PRIVATE_KEY=classpath:keys/jwt-siakad.local-key.pem
BACKEND_JWT_PUBLIC_KEY=classpath:certs/jwt-siakad.local.pem
BACKEND_JWT_ACCESS_TOKEN_EXPIRATION=15m
BACKEND_JWT_REFRESH_TOKEN_EXPIRATION=7d
BACKEND_JWT_COOKIE_DOMAIN=siakad.local.org
BACKEND_JWT_COOKIE_SECURE=true
BACKEND_JWT_COOKIE_SAME_SITE=Lax

# Hyperledger Fabric CA & Gateway
BLOCKCHAIN_NETWORK_NAME=siakad_network
FABRIC_CA_URL=https://localhost:7054
FABRIC_CA_MOCK=false
FABRIC_GATEWAY_ENDPOINT=peer0.org1.example.com:7051
FABRIC_GATEWAY_CHANNEL=mychannel
FABRIC_GATEWAY_CHAINCODE=basic
FABRIC_GATEWAY_MSP_ID=Org1MSP
FABRIC_GATEWAY_TLS_CERT_PATH=classpath:certs/peers-tls-bundle.pem
FABRIC_GATEWAY_CLIENT_CERT_PATH=classpath:certs/backend-fabric-gateway-client.crt
FABRIC_GATEWAY_CLIENT_KEY_PATH=classpath:keys/backend-fabric-gateway-client.key
```

### 3. Start MySQL & Run Liquibase Migrations

Liquibase is intentionally disabled on application startup (`spring.liquibase.enabled: false`) while Hibernate runs strictly in `validate` mode:

```bash
# Start MySQL container
docker compose up -d mysql

# Apply Liquibase schema migrations
./mvnw liquibase:update
```

### 4. Build & Run the Backend

```bash
./mvnw clean install
./mvnw spring-boot:run
```

Once running, interactive OpenAPI documentation is available at:
- **Swagger UI:** `http://localhost:8080/swagger-ui.html` (or `https://<host>:8080/swagger-ui.html` when SSL is enabled)

---

## Core Fabric & Passkey API Endpoints

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/auth/google` | Bootstrap authentication via Google ID token & issue JWT/refresh cookie |
| `GET` | `/api/me/passkeys` | List registered WebAuthn passkeys with AAGUID provider metadata |
| `POST` | `/api/fabric/register` | *(Admin)* Pre-register user enrollment ID & secret with Fabric CA |
| `POST` | `/api/fabric/enroll` | Submit client CSR + AES-256-GCM encrypted private key & wrapped DEK |
| `GET` | `/api/fabric/wallet` | Retrieve X.509 certificate and encrypted key envelope for client-side unlock |
| `POST` | `/api/fabric/transactions/prepare-proposal` | Build unsigned chaincode proposal & SHA-256 digest |
| `POST` | `/api/fabric/transactions/endorse` | Attach client ECDSA signature, collect peer endorsements, return unsigned tx |
| `POST` | `/api/fabric/transactions/submit` | Attach client ECDSA signature, submit to orderer, return commit digest |
| `POST` | `/api/fabric/transactions/commit-status` | Attach client ECDSA signature and confirm block commit (`VALID` status) |

---

## Citation

If you use or build upon this prototype in academic work, please cite the accompanying journal article (also indexed via [`CITATION.cff`](CITATION.cff)):

### APA
> Satriagama, I. M. P. P., Astawa, I. N. G. A., & Putrawan, A. A. (2026). Pemanfaatan Ekstensi PRF WebAuthn untuk Pembungkusan Kunci Privat Sisi Klien pada Penandatanganan Transaksi Offline Hyperledger Fabric: Purwarupa dan Evaluasi Kelayakan. *METHOMIKA: Jurnal Manajemen Informatika & Komputerisasi Akuntansi*, *10*(2), 607–621. https://doi.org/10.46880/jmika.Vol10No2.pp607-621

### BibTeX
```bibtex
@article{satriagama2026webauthn,
  author  = {Satriagama, I Made Prajna Paramahansa and Astawa, I Nyoman Gede Arya and Putrawan, Agus Adi},
  title   = {Pemanfaatan Ekstensi PRF WebAuthn untuk Pembungkusan Kunci Privat Sisi Klien pada Penandatanganan Transaksi Offline Hyperledger Fabric: Purwarupa dan Evaluasi Kelayakan},
  journal = {METHOMIKA: Jurnal Manajemen Informatika \& Komputerisasi Akuntansi},
  volume  = {10},
  number  = {2},
  pages   = {607--621},
  year    = {2026},
  month   = {10},
  issn    = {2620-4339},
  doi     = {10.46880/jmika.Vol10No2.pp607-621},
  url     = {https://doi.org/10.46880/jmika.Vol10No2.pp607-621}
}
```

---

## License

Licensed under the **Apache License, Version 2.0**. See [`LICENSE`](LICENSE) for the full license text.
