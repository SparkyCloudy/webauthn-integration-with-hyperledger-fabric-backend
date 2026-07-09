# PRD: Multi-Device WebAuthn Passkey Support & Management

> **Relates to:** [flutter_passkey_spring_security_prd.md](flutter_passkey_spring_security_prd.md), [backend-contract.md](backend-contract.md)  
> **Status:** Draft for review  
> **Owner:** Sprint 1 — Advanced Identity Management  
> **Author date:** 2026-06-02

---

## 1. Objective & Business Value

WebAuthn passkeys (biometrics/security keys) are securely tied to physical authenticators (a specific TPM chip inside a laptop, a smartphone's secure enclave, or a hardware Yubikey). 

To ensure **high availability** and **fault tolerance** (e.g., if a user loses their laptop or upgrades their phone), the system must support **multi-device passkey registrations**. This PRD defines the requirements for listing, registering, relabeling, and revoking multiple passkeys on a single account.

### Core Value Pillars
* **High Availability**: Users can register backup authenticators (e.g., register laptop touch ID and smartphone face ID).
* **Self-Service Recovery**: Losing a single device does not lock the user out if they have registered a backup device.
* **Granular Control**: Users can review their active security keys, track credential activity, and revoke lost devices instantly.

---

## 2. UX & Interaction Flows

The multi-device management center will reside inside the **Security Center** panel on the user's dashboard.

### 2.1 Passkey Listing (The Active Security Keys)
The Security Center displays an active list of all registered authenticators. Each item shows:
1. **Device Label**: User-friendly identifier (e.g. *"My Work Laptop"*, *"Personal iPhone"*).
2. **Registration Timestamp**: Date when the authenticator was linked.
3. **Last Active Timestamp**: Date/Time when the key was last used to sign in.
4. **Current Session indicator**: A distinctive green badge: **"Current Device"** pointing out the passkey used to authorize the current browser session.

### 2.2 Adding an Additional Device
1. User clicks **Add security key / Register new device** on the dashboard.
2. The UI triggers `/webauthn/register/options`. The backend populates the **`excludeCredentials`** list with all existing credentials.
3. The browser prompts the OS biometric display.
4. **Outcome A (Success)**: User registers a *new* physical authenticator. The backend registers the credential, and the list updates immediately.
5. **Outcome B (Duplicate/InvalidStateError)**: User tries to register the *same* authenticator that is already linked. The browser catches `InvalidStateError`, prevents duplication, and show a clear error message: *"This device is already linked to your account."*

### 2.3 Revoking a Device
1. User clicks the **Delete (Trash icon)** button next to a passkey.
2. A confirmation modal appears: *"Are you sure you want to revoke this security key? You will no longer be able to log in using this device."*
3. **Gating Rule**: If the user has only **one** registered passkey, the delete action is **hard blocked**. The UI must display: *"You must register a backup passkey before deleting your last remaining security key."*
4. Confirming the deletion makes a `DELETE` call to the server, and the UI removes the device from the list.

### 2.4 Renaming a Device
1. User clicks the **Rename (Edit icon)** button.
2. An inline text input opens displaying the current label.
3. The user types a custom label (max 40 characters) and clicks save.
4. The system sends a `PUT` request to update the label.

---

## 3. Backend API Contracts & Deltas

Spring Security 7 WebAuthn persists credentials in `UserCredentialRepository` but does **not** ship standard REST endpoints for managing them. The backend team must expose the following three endpoints:

### 3.1 Get Registered Passkeys
* **Method:** `GET /api/me/passkeys`
* **Headers:** `Authorization: Bearer <access_token>`
* **Success Response (200 OK):**
  ```json
  [
    {
      "credential_id": "ARs28...98s",
      "device_label": "My Laptop Touch ID",
      "created_at": "2026-06-01T15:20:00Z",
      "last_used_at": "2026-06-01T23:45:00Z",
      "is_current_device": true
    },
    {
      "credential_id": "Xy78z...a81",
      "device_label": "iPhone 15 face ID",
      "created_at": "2026-06-02T00:10:00Z",
      "last_used_at": "2026-06-02T00:12:00Z",
      "is_current_device": false
    }
  ]
  ```

### 3.2 Update Passkey Label
* **Method:** `PUT /api/me/passkeys/{credentialId}`
* **Headers:** `Authorization: Bearer <access_token>`
* **Request Body:**
  ```json
  {
    "device_label": "Work MacBook Pro"
  }
  ```
* **Success Response (200 OK):**
  ```json
  {
    "credential_id": "ARs28...98s",
    "device_label": "Work MacBook Pro",
    "status": "updated"
  }
  ```

### 3.3 Revoke/Delete Passkey
* **Method:** `DELETE /api/me/passkeys/{credentialId}`
* **Headers:** `Authorization: Bearer <access_token>`
* **Success Response (200 OK):**
  ```json
  {
    "credential_id": "ARs28...98s",
    "status": "revoked"
  }
  ```
* **Edge Case Error (400 Bad Request)**: User attempts to delete their last credential:
  ```json
  {
    "message": "Cannot revoke the last remaining security key. Register a backup key first.",
    "status_code": 400,
    "errors": ["last_credential_revocation_blocked"]
  }
  ```

---

## 4. Frontend Data & Architecture

To support the above spec, the Flutter frontend will be organized according to the Clean Architecture guidelines:

### 4.1 Data Models (DTOs)
```dart
@JsonSerializable(fieldRename: FieldRename.snake)
class PasskeySummaryModel {
  final String credentialId;
  final String deviceLabel;
  final DateTime createdAt;
  final DateTime lastUsedAt;
  final bool isCurrentDevice;
}
```

### 4.2 Error Gating & Interception
In `WebAuthnRepositoryImpl`, when performing registration, catch `InvalidStateError` specifically and map it to a typed domain error:
```dart
on DOMException catch (e) {
  if (e.name == 'InvalidStateError') {
    throw const WebAuthnAlreadyRegistered('This authenticator is already linked to this account.');
  }
}
```

---

## 5. Acceptance Criteria

| ID | Description | Target |
|---|---|---|
| **AC-M1** | Tapping "Register Passkey" with an already registered authenticator correctly triggers the `AlreadyRegistered` error banner without leaking console exceptions. | 100% |
| **AC-M2** | Tapping "Register Passkey" on a new smartphone successfully links the device as an additional passkey. | 100% |
| **AC-M3** | Security Center displays the full list of devices showing dates and "Current Device" indicator. | 100% |
| **AC-M4** | Renaming a device updates the label locally instantly (Optimistic UI) and commits to the backend. | 100% |
| **AC-M5** | Deleting the last remaining key is completely disabled in the UI, displaying a helpful hover/instruction tooltip. | 100% |
