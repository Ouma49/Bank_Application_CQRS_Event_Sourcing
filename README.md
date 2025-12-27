# Bank Application - CQRS & Event Sourcing with Axon Framework

This application implements a simple banking system using CQRS (Command Query Responsibility Segregation) and Event Sourcing patterns with Spring Boot and Axon Framework.

## Prerequisites
1.  **Docker**: Ensure Docker is running.
2.  **Axon Server**: Run `docker-compose up -d` to start Axon Server on port 8124 (gRPC) and 8024 (HTTP).
3.  **Java 21**: The application is built using Java 21.

## Running the Application
Run the `BankApplication` class from your IDE or use Maven:
```bash
mvn spring-boot:run
```

## Testing Functionalities

You can test the application using `curl`, Postman, or any HTTP client.

### 1. Create a New Account
**Endpoint**: `POST /commands/account/create`

```bash
curl -X POST http://localhost:8080/commands/account/create \
-H "Content-Type: application/json" \
-d '{
    "initialBalance": 1000.0,
    "currency": "EUR"
}'
```
**Expected Output**: A unique Account ID (e.g., `550e8400-e29b-41d4-a716-446655440000`).

### 2. Credit an Account
**Endpoint**: `POST /commands/account/credit`

Replace `{accountId}` with the ID returned from the creation step.

```bash
curl -X POST http://localhost:8080/commands/account/credit \
-H "Content-Type: application/json" \
-d '{
    "accountId": "{accountId}",
    "amount": 500.0,
    "currency": "EUR"
}'
```
**Expected Output**: `Credited`

### 3. Get Account Details (Query Side)
**Endpoint**: `GET /query/accounts/{accountId}`

```bash
curl -X GET http://localhost:8080/query/accounts/{accountId}
```
**Expected Output**: JSON object with account details (balance should be 1500.0).

### 4. Swagger UI (API Documentation)
**URL**: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- You can use this interface to test all endpoints interactively.
- The `v3/api-docs` are available at `http://localhost:8080/v3/api-docs`.

---

## Verifying in Axon Server

1.  Open the **Axon Dashboard**: [http://localhost:8024](http://localhost:8024)
2.  **Overview**: You should see your application (`Bank`) connected.
3.  **Search**: Click on "Search" in the top menu.
4.  **Query**: Type `Account` or match all events to see the event stream.
    - You will see `AccountCreatedEvent` and `AccountCreditedEvent` listed for your aggregate.
    - Click on an event to see the payload data.

## Verifying in H2 Database (Read Model)

1.  Open the **H2 Console**: [http://localhost:8080/h2-console](http://localhost:8080/h2-console)
2.  **JDBC URL**: `jdbc:h2:mem:bankdb`
3.  **User Name**: `sa`
4.  **Password**: (Leave empty)
5.  Click **Connect**.
6.  Run the query:
    ```sql
    SELECT * FROM ACCOUNT;
    ```
    You should see the projected state of your accounts, which matches the final state derived from events.
