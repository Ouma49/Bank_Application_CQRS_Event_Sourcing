# Event-Sourced Banking System with CQRS Architecture

**Academic Project - Distributed Systems & Microservices**

**Technologies**: Spring Boot 3.3.0 | Axon Framework 4.10.0 | PostgreSQL 15 | Axon Server | Docker

**Architecture Pattern**: Command Query Responsibility Segregation (CQRS) + Event Sourcing

---

## Table of Contents

1. [System Overview](#1-system-overview)
2. [Architecture & Design](#2-architecture--design)
3. [Event Flow Lifecycle](#3-event-flow-lifecycle)
4. [Project Structure](#4-project-structure)
5. [Command Side (Write Model)](#5-command-side-write-model)
6. [Query Side (Read Model)](#6-query-side-read-model)
7. [Database Layer](#7-database-layer)
8. [Axon Server](#8-axon-server)
9. [API Documentation](#9-api-documentation)
10. [Docker & Infrastructure](#10-docker--infrastructure)
11. [Security & Consistency](#11-security--consistency)
12. [Testing & Validation](#12-testing--validation)
13. [Common Issues & Solutions](#13-common-issues--solutions)
14. [Conclusion & Perspectives](#14-conclusion--perspectives)

---

## 1. System Overview

### 1.1 Project Purpose

This project implements a banking account management system demonstrating production-grade CQRS and Event Sourcing patterns using Axon Framework. The system separates write operations (commands) from read operations (queries), maintaining complete audit trails through event sourcing.

### 1.2 Business Domain

The system manages bank accounts with the following capabilities:
- Account creation with initial balance and currency
- Account crediting operations
- Real-time balance tracking
- Complete transaction history through event replay

### 1.3 Functional Scope

**Write Operations (Commands)**:
- Create new bank accounts
- Credit accounts with specified amounts

**Read Operations (Queries)**:
- Retrieve account details by ID
- View current balance and status

---

## 2. Architecture & Design

### 2.1 Architectural Style

#### CQRS (Command Query Responsibility Segregation)

CQRS separates the write model from the read model, allowing independent optimization and scaling:

- **Command Side**: Handles state changes through aggregates, enforces business rules, emits events
- **Query Side**: Optimized for read operations, denormalized views, eventual consistency

**Benefits**:
- Independent scaling of read and write workloads
- Optimized data models for specific use cases
- Clear separation of concerns
- Enhanced security through explicit write boundaries

#### Event Sourcing

Instead of storing current state, Event Sourcing persists all state changes as immutable events:

- **Event Store**: Complete history of all domain events (Axon Server)
- **Event Replay**: Reconstruct aggregate state from event sequence
- **Temporal Queries**: Query state at any point in time
- **Audit Trail**: Complete, immutable transaction history

**Benefits**:
- Complete audit trail for regulatory compliance
- Debugging through event replay
- Support for complex business analytics
- Natural fit for event-driven architectures

#### Why Axon Framework

Axon Framework provides production-ready infrastructure for CQRS and Event Sourcing:

- **Command/Query Gateways**: Decouples API from domain logic
- **Event Store Integration**: Seamless Axon Server connectivity
- **Aggregate Management**: Automatic event sourcing and snapshotting
- **Distributed Messaging**: Built-in support for distributed systems
- **Developer Experience**: Annotation-based programming model

### 2.2 Global Architecture Diagram

```
┌─────────────────────────────────────────────────────────────────────┐
│                          Client Layer                               │
│                    (REST API Consumers)                             │
└────────────────┬────────────────────────────┬───────────────────────┘
                 │                            │
                 ▼                            ▼
┌────────────────────────────┐    ┌──────────────────────────────────┐
│   Command Controller       │    │    Query Controller              │
│   POST /commands/account   │    │    GET /query/accounts/{id}      │
└────────────┬───────────────┘    └──────────────┬───────────────────┘
             │                                   │
             ▼                                   ▼
┌────────────────────────────┐    ┌──────────────────────────────────┐
│    CommandGateway          │    │     QueryGateway                 │
└────────────┬───────────────┘    └──────────────┬───────────────────┘
             │                                   │
             ▼                                   ▼
┌────────────────────────────┐    ┌──────────────────────────────────┐
│  COMMAND SIDE (Write)      │    │   QUERY SIDE (Read)              │
│                            │    │                                  │
│  ┌──────────────────────┐  │    │  ┌────────────────────────────┐ │
│  │ AccountAggregate     │  │    │  │  AccountEventHandler       │ │
│  │ - Business Logic     │  │    │  │  - Event Projections       │ │
│  │ - Invariant Checks   │  │    │  └────────────┬───────────────┘ │
│  └──────────┬───────────┘  │    │               │                 │
│             │              │    │               ▼                 │
│             │ emit         │    │  ┌────────────────────────────┐ │
│             ▼              │    │  │  PostgreSQL (Read DB)      │ │
│  ┌──────────────────────┐  │    │  │  - Account Entity          │ │
│  │  Events              │──┼────┼─▶│  - Denormalized Views      │ │
│  │  - AccountCreated    │  │    │  └────────────────────────────┘ │
│  │  - AccountCredited   │  │    │                                  │
│  └──────────┬───────────┘  │    │  ┌────────────────────────────┐ │
│             │              │    │  │  AccountQueryHandler       │ │
│             ▼              │    │  │  - Query Execution         │ │
│  ┌──────────────────────┐  │    │  └────────────────────────────┘ │
│  │  Axon Server         │  │    │                                  │
│  │  (Event Store)       │  │    └──────────────────────────────────┘
│  │  - Event Persistence │  │
│  │  - Event Bus         │  │
│  └──────────────────────┘  │
└────────────────────────────┘
```

**Component Interactions**:

1. Client sends command to Command Controller
2. Controller dispatches command via CommandGateway
3. Aggregate receives command, validates business rules
4. Aggregate emits domain events
5. Events persisted to Axon Server (Event Store)
6. Events published to Event Bus
7. Event Handlers receive events, update PostgreSQL
8. Client queries via Query Controller
9. Query Handler reads from PostgreSQL
10. Optimized read model returned to client

---

## 3. Event Flow Lifecycle

### Complete Event Flow Sequence

```
[Client] → [Command Controller] → [CommandGateway] → [Aggregate]
                                                          ↓
                                                    [Validation]
                                                          ↓
                                                    [Emit Event]
                                                          ↓
                                                    [Event Store]
                                                          ↓
                                                     [Event Bus]
                                                          ↓
                                                   [Event Handler]
                                                          ↓
                                                    [PostgreSQL]
                                                          ↓
[Client] ← [Query Controller] ← [QueryGateway] ← [Query Handler]
```

### Detailed Steps

**Step 1: Command Reception**
- Client sends HTTP POST to `/commands/account/create`
- Request body contains `CreateAccountRequestDTO`
- Controller generates UUID for new account

**Step 2: Command Dispatch**
- Controller creates `CreateAccountCommand` with validated data
- CommandGateway routes command to appropriate aggregate

**Step 3: Business Validation**
- Aggregate constructor receives command
- Validates business invariants (balance ≥ 0, currency valid)
- Throws exception if validation fails

**Step 4: Event Emission**
- Aggregate calls `AggregateLifecycle.apply(new AccountCreatedEvent(...))`
- Event contains immutable state snapshot
- No state modification in command handler

**Step 5: Event Persistence**
- Axon Framework persists event to Axon Server
- Event assigned sequence number and timestamp
- Event stored in append-only log

**Step 6: Event Publication**
- Event published to Event Bus
- All registered event handlers notified

**Step 7: Projection Update**
- `AccountEventHandler.on(AccountCreatedEvent)` invoked
- Creates JPA `Account` entity
- Persists to PostgreSQL within transaction

**Step 8: State Reconstruction**
- `@EventSourcingHandler` in aggregate applies event
- Aggregate state updated from event data
- State used for subsequent command validations

**Step 9: Query Execution**
- Client sends GET to `/query/accounts/{id}`
- QueryGateway routes to `AccountQueryHandler`
- Handler queries PostgreSQL directly
- Returns denormalized view optimized for reads

---

## 4. Project Structure

```
src/main/java/org/bank/
├── BankApplication.java              # Spring Boot entry point
├── aggregates/
│   └── AccountAggregate.java         # Event-sourced aggregate
├── commands/
│   ├── CreateAccountCommand.java     # Create account command
│   └── CreditAccountCommand.java     # Credit account command
├── events/
│   ├── AccountCreatedEvent.java      # Account created event
│   └── AccountCreditedEvent.java     # Account credited event
├── handlers/
│   └── AccountEventHandler.java      # Event → Read DB projection
├── queries/
│   └── GetAccountQuery.java          # Query object
├── entities/
│   └── Account.java                  # JPA entity (read model)
├── repositories/
│   └── AccountRepository.java        # Spring Data JPA repository
├── controllers/
│   ├── AccountCommandController.java # Write API endpoints
│   └── AccountQueryController.java   # Read API endpoints
├── dto/
│   ├── CreateAccountRequestDTO.java  # API request DTO
│   └── CreditRequestDTO.java         # API request DTO
└── enums/
    └── AccountStatus.java            # Account status enumeration
```

### Package Responsibilities

| Package | Responsibility | Persistence |
|---------|---------------|-------------|
| `aggregates` | Business logic, invariant enforcement, event emission | Event Store |
| `commands` | Write operation DTOs with `@TargetAggregateIdentifier` | None |
| `events` | Immutable domain events (past tense) | Event Store |
| `handlers` | Event → Read model projection, query handling | Read DB |
| `queries` | Read operation DTOs | None |
| `entities` | JPA entities for denormalized read model | PostgreSQL |
| `repositories` | Spring Data JPA repositories | PostgreSQL |
| `controllers` | REST API endpoints (command/query separation) | None |
| `dto` | API request/response objects | None |

---

## 5. Command Side (Write Model)

### 5.1 Aggregates

**AccountAggregate.java** - Event-sourced business entity

```java
@Aggregate
@NoArgsConstructor  // Required for Axon reconstruction
public class AccountAggregate {
    @AggregateIdentifier
    private String id;
    private BigDecimal balance;
    private String currency;
    private AccountStatus status;
```

**Key Characteristics**:
- Annotated with `@Aggregate` for Axon discovery
- Contains `@AggregateIdentifier` for routing
- No-arg constructor required for event replay
- State reconstructed from events, not database

### 5.2 Commands

**CreateAccountCommand.java**

```java
@Getter
public class CreateAccountCommand {
    @TargetAggregateIdentifier
    private final String id;
    private final BigDecimal initialBalance;
    private final String currency;
}
```

**Command Characteristics**:
- Immutable (final fields)
- `@TargetAggregateIdentifier` routes to specific aggregate instance
- Imperative naming (Create, Credit, Debit)
- Validated before reaching aggregate

### 5.3 Events

**AccountCreatedEvent.java**

```java
@Getter
public class AccountCreatedEvent {
    private final String id;
    private final BigDecimal initialBalance;
    private final String currency;
    private final AccountStatus status;
}
```

**Event Characteristics**:
- Immutable (final fields)
- Past tense naming (Created, Credited)
- No business logic
- Serialized to JSON via Jackson

### 5.4 Business Rules

**Invariant: Non-negative Balance**
```java
@CommandHandler
public AccountAggregate(CreateAccountCommand command) {
    if (command.getInitialBalance().compareTo(BigDecimal.ZERO) < 0) {
        throw new RuntimeException("Initial balance cannot be negative");
    }
    AggregateLifecycle.apply(new AccountCreatedEvent(...));
}
```

**Invariant: Positive Credit Amount**
```java
@CommandHandler
public void handle(CreditAccountCommand command) {
    if (command.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
        throw new RuntimeException("Credit amount must be positive");
    }
    // Additional validations...
}
```

**Invariant: Currency Consistency**
```java
if (!this.currency.equals(command.getCurrency())) {
    throw new RuntimeException("Currency mismatch");
}
```

---

## 6. Query Side (Read Model)

### 6.1 Event Handlers (Projections)

**AccountEventHandler.java**

```java
@Service
@AllArgsConstructor
@Transactional
public class AccountEventHandler {
    private final AccountRepository accountRepository;
    
    @EventHandler
    public void on(AccountCreatedEvent event) {
        Account account = new Account(
            event.getId(),
            event.getInitialBalance(),
            event.getStatus(),
            event.getCurrency()
        );
        accountRepository.save(account);
    }
}
```

**Projection Characteristics**:
- Annotated with `@EventHandler`
- Transactional updates to read database
- Idempotent event processing
- Denormalizes data for query optimization

### 6.2 Read Model Entities

**Account.java** - JPA Entity

```java
@Entity
@Data
public class Account {
    @Id
    private String id;
    private BigDecimal balance;
    @Enumerated(EnumType.STRING)
    private AccountStatus status;
    private String currency;
}
```

**Entity Characteristics**:
- Standard JPA entity with `@Entity`
- Optimized for read operations
- Denormalized structure
- No business logic

### 6.3 Repositories

**AccountRepository.java**

```java
public interface AccountRepository extends JpaRepository<Account, String> {
}
```

Spring Data JPA provides automatic implementation for standard CRUD operations.

### 6.4 PostgreSQL Schema

**Generated Table Structure**:

```sql
CREATE TABLE account (
    id VARCHAR(255) PRIMARY KEY,
    balance DECIMAL(19,2),
    currency VARCHAR(3),
    status VARCHAR(20)
);
```

---

## 7. Database Layer

### 7.1 PostgreSQL Configuration

**docker-compose.yml**

```yaml
postgres:
  image: postgres:15
  container_name: postgres
  environment:
    POSTGRES_USER: axonuser
    POSTGRES_PASSWORD: axonpass
    POSTGRES_DB: axondb
  ports:
    - "5433:5432"
  volumes:
    - postgres_data:/var/lib/postgresql/data
  networks:
    - axon-net
```

**application.properties**

```properties
spring.datasource.url=jdbc:postgresql://localhost:5433/axondb
spring.datasource.username=axonuser
spring.datasource.password=axonpass
spring.jpa.hibernate.ddl-auto=update
```

**Connection Strategy**:
- Port 5433 on host maps to 5432 in container (avoiding local PostgreSQL conflict)
- Persistent volume ensures data survives container restarts
- Shared network with Axon Server for inter-container communication

### 7.2 Database Verification

**PostgreSQL Database Content**

![PostgreSQL Database Content](./assets/content-of-database-postgresql.png)

*Figure 7.1: PostgreSQL database showing account table content with balances and status*

**Data Insertion Verification**

![Data Insertion into PostgreSQL](./assets/insertion-into-posgresql.png)

*Figure 7.2: Account data insertion and query results demonstrating successful event projection to read database*

**Database Verification demonstrates**:
- Successful table creation (`account` table)
- Proper column types (VARCHAR for id, DECIMAL for balance)
- Sample data insertion after account creation
- Query results showing balance updates after credit operations
- Data consistency between event store and read database

---

## 8. Axon Server

### 8.1 Role in Event Sourcing

Axon Server serves as the dedicated Event Store and Message Router:

**Event Store Functions**:
- Persistent storage of all domain events
- Append-only event log per aggregate
- Event replay for aggregate reconstruction
- Snapshot support for performance optimization

**Message Routing**:
- Command routing to aggregate instances
- Event publication to subscribed handlers
- Query distribution to query handlers

### 8.2 Dashboard Overview

**Axon Dashboard** (accessible at `http://localhost:8024`):

![Axon Server Bank Details](./assets/Axon-server-Bank-details.png)

*Figure 8.1: Axon Server showing Bank application connection details and context information*

![Axon Server Events](./assets/axonserver-events.png)

*Figure 8.2: Event Store interface displaying persisted events with sequence numbers*

![Axon Server Events Detail](./assets/Axon-server-events2.png)

*Figure 8.3: Detailed event view showing event payloads and metadata*

![Axon Server Commands](./assets/Axonserver-commands.png)

*Figure 8.4: Command handling view showing dispatched commands*

![Axon Server Command Details](./assets/Axon-server-command2.png)

*Figure 8.5: Detailed command execution status and results*

![Axon Server Queries](./assets/Axonserver-queries.png)

*Figure 8.6: Query handling view showing query execution tracking*

**Dashboard Features**:
- **Overview**: Connected applications and contexts
- **Search**: Event store queries and event inspection
- **Commands**: Command dispatch monitoring
- **Queries**: Query execution tracking
- **Event Processor**: Event handling status and progress

### 8.3 Event Store Validation

Events are stored with:
- Aggregate identifier
- Sequence number (ordering)
- Event type
- Payload (JSON serialized)
- Timestamp
- Metadata

### 8.4 Context Management

Default context `default` contains:
- All application events
- Command handlers
- Query handlers
- Event processors

---

## 9. API Documentation

### 9.1 Swagger UI

Accessible at `http://localhost:8080/swagger-ui.html`

![Swagger UI Overview](./assets/SwaggerAPIS.png)

*Figure 9.1: Swagger UI showing all available API endpoints (Commands and Queries)*

### 9.2 Command APIs

**POST /commands/account/create**

![Create Account Request](./assets/Swagger-post-create.png)

*Figure 9.2: Swagger UI showing Create Account command endpoint*

![Create Account Execution](./assets/Swagger-post-create2.png)

*Figure 9.3: Create Account command execution with request body*

Request:
```json
{
  "balance": 1000.00,
  "currency": "USD"
}
```

Response: `201 Created` with account ID

**PUT /commands/account/credit**

![Credit Account Request](./assets/Swagger_put-credit.png)

*Figure 9.4: Credit Account command endpoint*

![Credit Account Execution](./assets/swagger-put-credit2.png)

*Figure 9.5: Credit Account command execution with amount and currency parameters*

Request:
```json
{
  "accountId": "uuid-here",
  "amount": 500.00,
  "currency": "USD"
}
```

Response: `200 OK`

### 9.3 Query APIs

**GET /query/accounts/{id}**

![Query Account Response](./assets/swagger-get-accountquetycontroller.png)

*Figure 9.6: Query API response showing account details with updated balance after credit operation*

Response:
```json
{
  "id": "uuid-here",
  "balance": 1500.00,
  "status": "CREATED",
  "currency": "USD"
}
```

---

## 10. Docker & Infrastructure

### 10.1 Container Architecture

```yaml
services:
  axonserver:
    image: axoniq/axonserver:latest-jdk-17
    ports:
      - "8024:8024"  # Dashboard
      - "8124:8124"  # gRPC
    
  postgres:
    image: postgres:15
    ports:
      - "5433:5432"
```

### 10.2 Network Configuration

Custom bridge network `axon-net` enables:
- Service discovery by container name
- Isolated network segment
- Inter-container communication

### 10.3 Startup Sequence

**Docker Containers Status**

![Docker Containers](./assets/docker-container-axon-postgresql.png)

*Figure 10.1: Docker containers running - Axon Server and PostgreSQL*

```bash
docker-compose up -d
# Wait for containers to be healthy
mvn spring-boot:run
```

**Application Startup Logs**

![Application Startup Logs](./assets/insertion-into-posgresql.png)

*Figure 10.2: Application logs showing successful event processing and database insertion*

---

## 11. Security & Consistency

### 11.1 Event Immutability

Events use `final` fields and `@Getter` only (no setters):
```java
@Getter
public class AccountCreatedEvent {
    private final String id;  // Immutable
}
```

### 11.2 Aggregate Invariants

Business rules enforced in command handlers before event emission:
- Balance validation
- Currency consistency
- Status transitions

### 11.3 Separation of Concerns

- Commands modify state (write model)
- Queries read state (read model)
- No shared database between command and query sides

### 11.4 Read Model Isolation

PostgreSQL updated exclusively by event handlers, never directly by controllers.

---

## 12. Testing & Validation

### 12.1 Manual Testing via Swagger

1. Create account via POST `/commands/account/create`
2. Verify event in Axon Dashboard
3. Query account via GET `/query/accounts/{id}`
4. Credit account via PUT `/commands/account/credit`
5. Verify balance update in query response

### 12.2 Axon Dashboard Validation

- Event sequence numbers increment correctly
- Events contain expected payloads
- No duplicate events for same aggregate

### 12.3 Database Consistency

```sql
SELECT * FROM account WHERE id = 'uuid';
-- Verify balance matches event sequence
```

---

## 13. Common Issues & Solutions

### 13.1 Docker Networking

**Issue**: Application cannot connect to Axon Server  
**Solution**: Use `localhost:8124` when running app on host, `axonserver:8124` when containerized

### 13.2 PostgreSQL Access

**Issue**: Port 5432 already in use  
**Solution**: Map to different host port (5433) in docker-compose.yml

### 13.3 Axon Connectivity

**Issue**: `Connection refused` to Axon Server  
**Solution**: Ensure Axon Server container is running and healthy before starting application

---

## 14. Conclusion & Perspectives

### 14.1 Achievements

- Production-grade CQRS implementation
- Complete event sourcing with Axon Framework
- Separation of write and read models
- Immutable event store with full audit trail
- Containerized infrastructure with Docker
- RESTful API with Swagger documentation

### 14.2 Scalability

**Horizontal Scaling**:
- Read side can scale independently with read replicas
- Event handlers can be distributed across multiple instances
- Axon Server supports clustering for high availability

**Performance Optimization**:
- Aggregate snapshots reduce event replay overhead
- Read model denormalization optimizes query performance
- Caching layer can be added to query side

### 14.3 Possible Improvements

**Technical Enhancements**:
- Implement saga pattern for distributed transactions
- Add event upcasting for schema evolution
- Implement CQRS projections for analytics
- Add event replay functionality for debugging

**Business Features**:
- Account debit operations
- Transfer between accounts
- Account closure workflow
- Transaction history queries

**Infrastructure**:
- Monitoring with Prometheus/Grafana
- Distributed tracing with Jaeger
- CI/CD pipeline integration
- Automated testing suite

---
---

**Designed, implemented, and documented by Oumayma Daoudi ❤️**  
Focused on CQRS, Event Sourcing, and scalable distributed systems

