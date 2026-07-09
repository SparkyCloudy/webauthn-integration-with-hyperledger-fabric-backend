# Product Requirement Document (PRD): Transactional Domain Event Orchestration

## 1. Executive Summary & Objective

In a standard layered architecture, registering a student would require the user registration service to directly call the blockchain registration service. This introduces **tight coupling**, violating clean boundaries: the core student database module shouldn't need to know that a blockchain network even exists.

This PRD specifies the **decoupled Domain Event Orchestration System** for the SIAKAD Monolith. By introducing a framework-agnostic **Domain Event** (`UserPreRegisteredEvent`), we decouple the core `user` module from the extension `fabric` module. 

The primary goals are:
* **Zero Dependency Leakage**: The core `user` module is completely oblivious to the `fabric` module. It simply broadcasts that a business milestone occurred.
* **Strict Transactional Safety**: Fabric CA operations are strictly segregated so they only execute **after** the local MySQL transaction successfully commits, ensuring both networks stay perfectly synchronized.
* **Framework Independence**: The application layer remains pure Java, allowing future migrations from Spring in-memory events to RabbitMQ or Apache Kafka with zero modifications to core business logic.

---

## 2. System Architecture & Boundaries

```mermaid
graph TD
    subgraph Core User Module [Core User Module - Clean Java]
        UC[PreRegisterUserUseCase] -->|1. Invokes| Port[EventPublisher Port]
    end

    subgraph Infrastructure Layer [Spring Boot Tech Shell]
        Port -->|2. Implemented by| Adapter[SpringEventPublisher Adapter]
        Adapter -->|3. Dispatches via| EventBus[Spring ApplicationEventPublisher]
    end

    subgraph Blockchain Fabric Module [Fabric Module - Extension]
        EventBus -->|4. Listens AFTER_COMMIT| Listener[FabricRegistrationEventListener]
        Listener -->|5. Triggers| FabricUC[PreRegisterFabricIdentityUseCase]
        FabricUC -->|6. Provisions| FabricCA[(Fabric CA Server)]
    end
```

### Dependency Direction (Strict DDD)
* **Core to Extension**: Core modules (like `user` or `shared`) must **never** import or depend on extension modules (like `fabric`).
* **Extension to Core**: Extension modules are allowed to listen to core domain events.
* This event-driven pattern ensures that if the `fabric` module is deleted, the core SIAKAD system compiles and runs flawlessly without a single code change in the `user` module.

---

## 3. Detailed Technical Requirements

### 3.1 Generic Event Publisher Port (Dependency Inversion)
* **Location**: `id.ac.pnb.siakad.shared.application.port.EventPublisher`
* **Contract**: A generic, reusable Java interface:
  ```java
  public interface EventPublisher<T> {
      void publish(T event);
  }
  ```

### 3.2 The Integration Event DTO
* **Location**: `id.ac.pnb.siakad.user.application.dto.UserPreRegisteredEvent`
* **Specification**: An immutable, optimized Java `record` class carrying only basic identity payload (emails, roles) to prevent Domain Aggregate or JPA Entity leakage across module boundaries.

### 3.3 Transaction-Aware Event Listener (`AFTER_COMMIT`)
* **Location**: `id.ac.pnb.siakad.fabric.infrastructure.adapter.FabricRegistrationEventListener`
* **Specification**: Must be annotated with `@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)`.
* **Behavior**:
  * If the local MySQL user transaction fails or rolls back, the listener **must not** fire, preventing orphaned Fabric CA credentials.
  * If the MySQL transaction commits successfully, the listener fires asynchronously or in a separate thread.

---

## 4. Resilience & Concurrency Matrix

External blockchain integrations can fail due to network timeouts, container resets, or CA database locks. The event system must handle failures gracefully without impacting the user's primary registration workflow.

| Scenario | Local MySQL Status | Fabric CA Status | Outbox Message Status | System Action / Recovery |
| :--- | :--- | :--- | :--- | :--- |
| **Normal Flow** | ✅ Committed | ✅ Registered | ✅ Queued (PENDING) | System successfully creates user, CA returns secret, Outbox schedules email credentials. |
| **Local MySQL DB Fails** | ❌ Rolled back | 🚫 Not Triggered | 🚫 Not Triggered | The transaction fails. The event listener never fires. No orphaned CA account is created. |
| **Fabric CA Container is Offline** | ✅ Committed | ❌ Failed | 🚫 Not Triggered | The event listener catches the exception, logs an admin warning, and exits. The user remains created in the SQL database. |
| **Outbox DB Write Fails** | ✅ Committed | ✅ Registered | ❌ Failed | The Fabric registration transaction rolls back internally in the listener. CA registrar is updated, but status remains PENDING. |

### Administrative Rescue Flow (Manual Retry)
If the **Fabric CA is offline** during the initial event dispatch:
1. The student is created in the database, but has no Fabric Registration.
2. The BAAK/JTI CA server comes back online.
3. The Admin opens the student's profile on the dashboard and clicks **"Provision Blockchain Wallet"**.
4. The dashboard hits `POST /api/fabric/register` which manually executes the `PreRegisterFabricIdentityUseCase` to restore complete synchronization.

---

## 5. Sequence Diagram

```mermaid
sequenceDiagram
    autonumber
    actor Admin
    participant UserController
    participant PreRegisterUserUseCase
    participant EventPublisher
    participant Database
    participant FabricRegistrationEventListener
    participant PreRegisterFabricIdentityUseCase
    participant FabricCA

    Admin->>UserController: POST /api/users (email, role)
    UserController->>PreRegisterUserUseCase: execute()
    
    Note over PreRegisterUserUseCase: Perform SQL writes
    PreRegisterUserUseCase->>Database: save(newUser)
    
    Note over PreRegisterUserUseCase: Publish via Shared Port
    PreRegisterUserUseCase->>EventPublisher: publish(UserPreRegisteredEvent)
    
    PreRegisterUserUseCase-->>UserController: return UserProfile
    UserController-->>Admin: HTTP 201 Created
    
    Note over Database: Transaction Successfully Commits!
    
    Database-->>FabricRegistrationEventListener: Trigger AFTER_COMMIT
    activate FabricRegistrationEventListener
    FabricRegistrationEventListener->>PreRegisterFabricIdentityUseCase: execute()
    
    Note over PreRegisterFabricIdentityUseCase: Contact Blockchains
    PreRegisterFabricIdentityUseCase->>FabricCA: POST /api/v1/register
    FabricCA-->>PreRegisterFabricIdentityUseCase: 201 Created (Secret)
    
    PreRegisterFabricIdentityUseCase->>Database: Save FabricRegistration & Outbox Task
    deactivate FabricRegistrationEventListener
```
