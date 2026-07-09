# WebAuthn/Passkey Implementation Specification (PRD)

This document serves as the final **Product Requirement Document (PRD) and Technical Specification** for the WebAuthn/Passkey passwordless authentication system successfully implemented in the **SIAKAD Politeknik Negeri Bali** modular monolith backend.

---

## 1. Executive Summary & Design Philosophy

The SIAKAD application enforces a **100% password-free authentication policy** to eliminate credential harvesting, phishing, and password fatigue.
* **Onboarding & Recovery Channel**: Google OAuth2 (exclusive channel for pre-registered academic email verification).
* **Primary Authentication Vector**: WebAuthn/Passkeys (biometric/PIN daily passwordless logins).
* **Architectural Style**: Pragmatic Clean Architecture, Domain-Driven Design (DDD), and Stateless REST API.

---

## 2. Technical Stack

* **Backend Framework**: Spring Boot 4.0.5 / Spring Security 6.4+ (Native WebAuthn integration)
* **Underlying Verifier**: WebAuthn4J (`com.webauthn4j`)
* **Persistence**: MySQL via Spring Data JPA (Hibernate)
* **Migrations**: Liquibase
* **Data Mapping**: MapStruct
* **Serialization**: Jackson JSON Databind

---

## 3. Database Schema Specification

All WebAuthn credential metadata is persisted inside the `user_credentials` table. The schema was successfully upgraded using Liquibase changesets to support complete FIDO2 attestation and user verification flags.

### Liquibase Changelog (`user_credentials` Schema)
```yaml
databaseChangeLog:
- changeSet:
    id: 20260524100745-create-user-credentials
    author: root (generated)
    changes:
    - createTable:
        tableName: user_credentials
        columns:
        - column:
            name: credential_id
            type: VARCHAR(255)
            constraints:
              nullable: false
              primaryKey: true
              primaryKeyName: user_credentialsPK
        - column:
            name: user_id
            type: BINARY(16)
            constraints:
              nullable: false
        - column:
            name: public_key
            type: TEXT
            constraints:
              nullable: false
        - column:
            name: signature_count
            type: INT
            constraints:
              nullable: false
        - column:
            name: label
            type: VARCHAR(255)
        - column:
            name: transports
            type: VARCHAR(255)
        - column:
            name: backup_eligible
            type: BIT
            constraints:
              nullable: false
        - column:
            name: backup_state
            type: BIT
            constraints:
              nullable: false
        - column:
            name: created_at
            type: datetime(6)
            constraints:
              nullable: false
        - column:
            name: last_used
            type: datetime(6)

- changeSet:
    id: 20260524132000-add-attestation-fields
    author: antigravity
    changes:
    - addColumn:
        tableName: user_credentials
        columns:
        - column:
            name: uv_initialized
            type: BIT
            constraints:
              nullable: false
            defaultValueBoolean: false
        - column:
            name: attestation_object
            type: TEXT
        - column:
            name: attestation_client_data_json
            type: TEXT
```

---

## 4. Backend Implementation Architecture

The implementation strictly respects layer boundaries to prevent technology details from infecting domain boundaries.

```mermaid
graph TD
    subgraph Infrastructure Layer
        Controller[AuthController]
        Filter[WebAuthnAuthenticationFilter]
        SuccessHandler[WebAuthnSuccessHandler]
        CredRepo[UserCredentialRepositoryAdapter]
        UserRepo[PublicKeyCredentialUserEntityRepositoryAdapter]
        JpaEntity[UserCredentialJpaEntity]
        Mapper[UserCredentialMapper]
    end

    subgraph Application Layer
        UserGateway[UserQueryGateway]
        Port1[UserCredentialRepository]
        Port2[PublicKeyCredentialUserEntityRepository]
    end

    subgraph Domain Layer
        UserModel[UserModel]
    end

    Filter -->|1. Intercept /login/webauthn| SuccessHandler
    SuccessHandler -->|2. Query User Details| UserGateway
    CredRepo -->|3. Load/Save Credential| JpaEntity
    CredRepo -->|4. Map DTO| Mapper
    UserRepo -->|5. Match Handle| UserGateway
```

### 4.1. JPA Entity (`UserCredentialJpaEntity.java`)
Represents the database structure mapped through JPA.
* Stores binary columns like `user_id` as raw standard Java `UUID`.
* Stores keys and attestation properties as Base64Url safe encoded strings.

### 4.2. Clean MapStruct Converter (`UserCredentialMapper.java`)
Acts as a bidirectional translation layer between JPA entities and Spring Security's `CredentialRecord`.
* **UUID to Bytes (16-byte raw array)**: Handles exact bit-shifting serialization for user handles to guarantee browser compatibility.
* **Base64Url Conversion**: Translates COSE public keys and binary attestation objects safely.

### 4.3. Spring Security Persistence Adapters
* **`UserCredentialRepositoryAdapter`**: Bridges our JPA repository and Spring Security's `UserCredentialRepository` to securely retrieve, save, and update authentication keys.
* **`PublicKeyCredentialUserEntityRepositoryAdapter`**: Maps Spring Security's user-handle queries to the query gateway of the user module, fully avoiding JPA cross-module leakage.

### 4.4. Stateless JWT Security Integration (`WebAuthnSuccessHandler.java`)
Because REST APIs are stateless, we intercept successful WebAuthn logins and issue JWTs. Since the WebAuthn filter is managed internally by Spring Security's DSL, we leverage an `ObjectPostProcessor` to intercept the filter and swap out its success handler.

```java
// SecurityConfig.java
.webAuthn(webAuthn -> webAuthn
    .rpName(webauthnProperties.getRpName())
    .rpId(webauthnProperties.getRpId())
    .allowedOrigins(webauthnProperties.getOrigins().toArray(new String[0]))
    .withObjectPostProcessor(new ObjectPostProcessor<WebAuthnAuthenticationFilter>() {
      @Override
      public <O extends WebAuthnAuthenticationFilter> O postProcess(O filter) {
        filter.setAuthenticationSuccessHandler(webAuthnSuccessHandler);
        return filter;
      }
    }));
```

#### Success Response Strategy:
Upon successful verification, the `WebAuthnSuccessHandler`:
1. Fetches the authenticated user's profile from `UserQueryGateway`.
2. Generates the standard stateless claims (`email`, `display_name`, `picture`, `role`).
3. Emits a custom access token in the JSON body:
   ```json
   {
     "access": "eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9..."
   }
   ```
4. Emits a secure, HttpOnly cookie `refresh_token` in the response headers.

---

## 5. Security & Network Configuration

### 5.1. Dynamic Origin Security (`application.yml`)
To prevent origin-based session hijacking, all authorized domains are whitelisted. Both WebAuthn4J and CORS are updated to support the Flutter Web client origin:

```yaml
frontend:
  url:
    - ${FRONTEND_URL:http://localhost:5151}

webauthn:
  rp-id: ${WEBAUTHN_RP_ID:localhost}
  rp-name: SIAKAD Politeknik Negeri Bali
  origins:
    - ${FRONTEND_URL:http://localhost:5151}
  timeout-millis: 60000
  user-verification: required # Mandatory biometric/PIN matching
  require-prf: true # PRF cryptographic key expansion
```

### 5.2. Core Database-backed UserDetailsService
Constructs the standard Spring Security `UserDetails` dynamically from the database to securely support roles and authentication scopes:
```java
@Bean
public UserDetailsService userDetailsService() {
  return username -> userQueryGateway.findByEmail(username)
      .map(user -> org.springframework.security.core.userdetails.User.withUsername(user.email())
          .password("") // Password-free
          .roles(user.role().name())
          .build())
      .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
}
```

---

## 6. End-to-End Cryptographic Authentication Workflows

### 6.1. Registration Ceremony (Passkey Setup)

```mermaid
sequenceDiagram
    autonumber
    actor User as Student / Lecturer
    participant Browser as Client Browser (WebAuthn API)
    participant Backend as Spring Boot API
    participant DB as MySQL DB

    User->>Browser: Click "Register Passkey"
    Browser->>Backend: GET /webauthn/register/options (JWT Authenticated)
    Backend->>DB: Query User Profile by Email
    Backend->>Backend: Generate Challenge & User Handle (16-byte UUID)
    Backend-->>Browser: Return options JSON (Challenge + RP details)
    Browser->>User: Prompt biometric / PIN
    User->>Browser: Verify identity
    Browser->>Browser: Generate private/public key pair in hardware
    Browser->>Backend: POST /webauthn/register (attestationObject + clientDataJSON)
    Backend->>Backend: Verify signature & origin matching
    Backend->>DB: Save credential to user_credentials (attestation stored)
    Backend-->>Browser: HTTP 200 OK (Registration Successful)
```

### 6.2. Authentication Ceremony (Passwordless Daily Login)

```mermaid
sequenceDiagram
    autonumber
    actor User as Student / Lecturer
    participant Browser as Client Browser (WebAuthn API)
    participant Backend as Spring Boot API
    participant DB as MySQL DB

    User->>Browser: Click "Sign In with Passkey"
    Browser->>Backend: POST /webauthn/authenticate/options
    Backend->>DB: Load stored credential records
    Backend-->>Browser: Return options JSON (Challenge + allowedCredentials list)
    Browser->>User: Prompt biometric / PIN
    User->>Browser: Verify identity
    Browser->>Browser: Generate cryptographic assertion signature
    Browser->>Backend: POST /login/webauthn (credentialId + signature + clientDataJSON)
    Backend->>DB: Query credential by ID
    Backend->>Backend: Verify cryptographic assertion & signature count
    Backend->>DB: Load UserDetails & verify roles
    Backend->>Backend: Generate Access Token & Refresh Token (JWT)
    Backend-->>Browser: HTTP 200 OK with Access Token JSON & Refresh Cookie
    Browser->>User: Redirect to Academic Dashboard
```
