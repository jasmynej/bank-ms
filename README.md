# Bank Application MVP - Microservices Architecture

## Overview

This is a production-ready microservices implementation for a Bank Application MVP, featuring:

- **4 Microservices**: User Authentication, Account Management, Transaction Processing, and Notifications
- **Event-Driven Architecture**: Kafka for asynchronous messaging
- **Resilience Patterns**: Circuit breakers with Resilience4j
- **Security**: JWT authentication, BCrypt password hashing, internal API keys
- **Database**: PostgreSQL with schema-per-service isolation
- **Containerization**: Docker and Docker Compose for easy deployment

---

## Architecture

### Services

| Service | Port | Description | Key Features |
|---------|------|-------------|-------------|
| **user-auth-service** | 8081 | User registration and authentication | JWT token generation, BCrypt password hashing |
| **account-service** | 8082 | Bank account management | Account creation, balance queries, ownership validation |
| **transaction-service** | 8083 | Transaction processing | Deposits, withdrawals, transfers, Kafka event publishing |
| **notification-service** | 8084 | Notification management | Kafka event consumption, notification audit trail |

### Technology Stack

- **Language**: Java 17
- **Framework**: Spring Boot 3.2.0
- **Database**: PostgreSQL 15
- **Messaging**: Apache Kafka 3.x
- **Build Tool**: Maven 3.8+
- **Containerization**: Docker & Docker Compose

### Shared Library

**Artifact**: `bank-application-mvp-shared:1.0.0-SNAPSHOT`

**Components**:
- `JwtUtils` - JWT token generation and validation
- `ApiResponse<T>` - Standardized REST response wrapper
- `TransactionEvent` - Kafka event DTO
- `AccountBalanceUpdateRequest` - Internal API DTO

---

## Prerequisites

- **JDK 17** or higher
- **Maven 3.8+**
- **Docker 24+** and **Docker Compose**
- **Git**

---

## Quick Start

### Step 1: Build Shared Library

```bash
cd src
mvn clean install
```

This installs the shared library to your local Maven repository.

### Step 2: Generate Secrets

```bash
# Generate JWT secret (base64-encoded, 64 bytes)
openssl rand -base64 64

# Generate internal API key (hex, 32 bytes)
openssl rand -hex 32
```

### Step 3: Create Environment File

Copy the template and fill in your secrets:

```bash
cp .env.template .env
```

Edit `.env` and replace placeholders:

```env
DB_NAME=bankdb
DB_USERNAME=postgres
DB_PASSWORD=your-secure-password
JWT_SECRET_KEY=<paste-base64-jwt-secret-here>
INTERNAL_API_KEY=<paste-hex-api-key-here>
```

⚠️ **CRITICAL**: Never commit `.env` to version control!

### Step 4: Start Infrastructure

```bash
# Start all services with Docker Compose
docker-compose up -d

# View logs
docker-compose logs -f

# Check service health
curl http://localhost:8081/actuator/health  # user-auth-service
curl http://localhost:8082/actuator/health  # account-service
curl http://localhost:8083/actuator/health  # transaction-service
curl http://localhost:8084/actuator/health  # notification-service
```

---

## Testing the System

### 1. Register a User

```bash
curl -X POST http://localhost:8081/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "John",
    "lastName": "Doe",
    "email": "john.doe@example.com",
    "password": "password123"
  }'
```

**Expected Response**:
```json
{
  "success": true,
  "message": "User registered successfully",
  "data": {
    "userId": "<UUID>",
    "email": "john.doe@example.com",
    "createdAt": "2025-01-15T10:30:00"
  }
}
```

### 2. Login and Get JWT Token

```bash
curl -X POST http://localhost:8081/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "john.doe@example.com",
    "password": "password123"
  }'
```

**Expected Response**:
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "token": "<JWT_TOKEN>",
    "expiresIn": 3600
  }
}
```

**Save the JWT token** for subsequent requests.

### 3. Create a Bank Account

```bash
curl -X POST http://localhost:8082/api/accounts \
  -H "Authorization: Bearer <JWT_TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{
    "accountType": "CHECKING"
  }'
```

**Expected Response**:
```json
{
  "success": true,
  "message": "Account created successfully",
  "data": {
    "accountId": "<ACCOUNT_UUID>",
    "accountNumber": "1234567890123456",
    "accountType": "CHECKING",
    "balance": 0.00,
    "createdAt": "2025-01-15T10:35:00"
  }
}
```

**Save the accountId** for transaction requests.

### 4. Deposit Funds

```bash
curl -X POST http://localhost:8083/api/transactions/deposit \
  -H "Authorization: Bearer <JWT_TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{
    "accountId": "<ACCOUNT_UUID>",
    "amount": 1000.00
  }'
```

**Expected Response**:
```json
{
  "success": true,
  "message": "Deposit successful",
  "data": {
    "transactionId": "<TRANSACTION_UUID>",
    "accountId": "<ACCOUNT_UUID>",
    "type": "DEPOSIT",
    "amount": 1000.00,
    "status": "COMPLETED",
    "timestamp": "2025-01-15T10:40:00"
  }
}
```

### 5. Check Account Balance

```bash
curl -X GET http://localhost:8082/api/accounts/<ACCOUNT_UUID> \
  -H "Authorization: Bearer <JWT_TOKEN>"
```

**Expected Response**:
```json
{
  "success": true,
  "message": "Account retrieved successfully",
  "data": {
    "accountId": "<ACCOUNT_UUID>",
    "accountNumber": "1234567890123456",
    "accountType": "CHECKING",
    "balance": 1000.00,
    "createdAt": "2025-01-15T10:35:00"
  }
}
```

### 6. Withdraw Funds

```bash
curl -X POST http://localhost:8083/api/transactions/withdraw \
  -H "Authorization: Bearer <JWT_TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{
    "accountId": "<ACCOUNT_UUID>",
    "amount": 250.00
  }'
```

### 7. Transfer Between Accounts

```bash
curl -X POST http://localhost:8083/api/transactions/transfer \
  -H "Authorization: Bearer <JWT_TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{
    "sourceAccountId": "<SOURCE_ACCOUNT_UUID>",
    "destinationAccountId": "<DESTINATION_ACCOUNT_UUID>",
    "amount": 100.00
  }'
```

### 8. View Transaction History

```bash
curl -X GET "http://localhost:8083/api/transactions?accountId=<ACCOUNT_UUID>&page=0&size=20" \
  -H "Authorization: Bearer <JWT_TOKEN>"
```

**Expected Response** (paginated):
```json
{
  "success": true,
  "message": "Transaction history retrieved successfully",
  "data": {
    "content": [
      {
        "transactionId": "<UUID>",
        "type": "DEPOSIT",
        "amount": 1000.00,
        "status": "COMPLETED",
        "timestamp": "2025-01-15T10:40:00"
      },
      {
        "transactionId": "<UUID>",
        "type": "WITHDRAWAL",
        "amount": 250.00,
        "status": "COMPLETED",
        "timestamp": "2025-01-15T10:45:00"
      }
    ],
    "page": 0,
    "size": 20,
    "totalElements": 2
  }
}
```

---

## Database Schema

Each service owns its own PostgreSQL schema:

### user_auth Schema

```sql
CREATE TABLE user_auth.users (
    id UUID PRIMARY KEY,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL
);
```

### account Schema

```sql
CREATE TABLE account.accounts (
    id UUID PRIMARY KEY,
    account_number VARCHAR(20) NOT NULL UNIQUE,
    user_id UUID NOT NULL,
    account_type account.account_type NOT NULL,
    balance DECIMAL(19, 2) NOT NULL DEFAULT 0.00,
    created_at TIMESTAMP NOT NULL,
    CONSTRAINT balance_non_negative CHECK (balance >= 0)
);
```

### transaction Schema

```sql
CREATE TABLE transaction.transactions (
    id UUID PRIMARY KEY,
    account_id UUID NOT NULL,
    type transaction.transaction_type NOT NULL,
    amount DECIMAL(19, 2) NOT NULL,
    status transaction.transaction_status NOT NULL,
    transfer_group_id UUID,
    timestamp TIMESTAMP NOT NULL
);
```

### notification Schema

```sql
CREATE TABLE notification.notifications (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    account_id UUID NOT NULL,
    transaction_id UUID NOT NULL,
    message TEXT NOT NULL,
    notification_type notification.notification_type NOT NULL,
    created_at TIMESTAMP NOT NULL
);
```

---

## Kafka Topics

| Topic | Producer | Consumer | Event Type |
|-------|----------|----------|------------|
| `transaction-events` | transaction-service | notification-service | TransactionCompleted |

**Event Schema**:
```json
{
  "transactionId": "<UUID>",
  "accountId": "<UUID>",
  "type": "DEPOSIT | WITHDRAWAL | TRANSFER",
  "amount": 1000.00,
  "userId": "<UUID>",
  "timestamp": "2025-01-15T10:40:00"
}
```

---

## Security

### JWT Authentication

- **Issuer**: user-auth-service
- **Validators**: account-service, transaction-service
- **Algorithm**: HS256
- **Expiry**: 1 hour (configurable)
- **Secret**: Base64-encoded, stored in environment variable

### Password Security

- **Hashing**: BCrypt with Spring Security Crypto
- **Minimum Length**: 8 characters
- **Storage**: Never store plaintext passwords

### Service-to-Service Authentication

- **Method**: Internal API key (X-Internal-API-Key header)
- **Usage**: transaction-service → account-service balance updates
- **Storage**: Environment variable (INTERNAL_API_KEY)

### Ownership Validation

- Extract userId from JWT token
- Validate userId matches resource owner before operations
- Prevents unauthorized access to accounts/transactions

---

## Circuit Breaker Configuration

**Service**: transaction-service → account-service

**Configuration** (Resilience4j):
```yaml
resilience4j:
  circuitbreaker:
    instances:
      accountService:
        slidingWindowSize: 10
        minimumNumberOfCalls: 5
        failureRateThreshold: 50
        waitDurationInOpenState: 10s
```

**Fallback Behavior**: Returns error message indicating service unavailability

---

## Development

### Running Services Locally (Without Docker)

#### Prerequisites
- PostgreSQL 15 running on localhost:5432
- Kafka running on localhost:9092

#### Build Shared Library
```bash
cd src
mvn clean install
```

#### Run Each Service
```bash
# Terminal 1 - User Auth Service
cd user-auth-service
mvn spring-boot:run

# Terminal 2 - Account Service
cd account-service
mvn spring-boot:run

# Terminal 3 - Transaction Service
cd transaction-service
mvn spring-boot:run

# Terminal 4 - Notification Service
cd notification-service
mvn spring-boot:run
```

---

## Troubleshooting

### Service Won't Start

**Check logs**:
```bash
docker-compose logs <service-name>
```

**Common Issues**:
1. **Database connection failed**: Ensure PostgreSQL is running and credentials are correct
2. **JWT secret not set**: Check `.env` file has `JWT_SECRET_KEY` defined
3. **Port already in use**: Stop conflicting services or change port in `docker-compose.yml`

### Kafka Connection Issues

**Verify Kafka is running**:
```bash
docker-compose logs kafka
```

**Check topic creation**:
```bash
docker exec -it bank-mvp-kafka kafka-topics --bootstrap-server localhost:9092 --list
```

### Database Migration Failures

**Check Flyway logs**:
```bash
docker-compose logs <service-name> | grep Flyway
```

**Manual schema inspection**:
```bash
docker exec -it bank-mvp-postgres psql -U postgres -d bankdb
\dn  # List schemas
\dt user_auth.*  # List tables in user_auth schema
```

### Circuit Breaker Testing

**Stop account-service**:
```bash
docker-compose stop account-service
```

**Attempt transaction** (should trigger circuit breaker):
```bash
curl -X POST http://localhost:8083/api/transactions/deposit \
  -H "Authorization: Bearer <JWT_TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{"accountId": "<UUID>", "amount": 100.00}'
```

**Expected Response**:
```json
{
  "success": false,
  "message": "Account service is currently unavailable. Please try again later."
}
```

---

## Monitoring

### Health Checks

All services expose Spring Boot Actuator health endpoints:

```bash
curl http://localhost:8081/actuator/health
curl http://localhost:8082/actuator/health
curl http://localhost:8083/actuator/health
curl http://localhost:8084/actuator/health
```

### Circuit Breaker Status

```bash
curl http://localhost:8083/actuator/circuitbreakers
```

---

## Production Deployment Considerations

### Security

1. ✅ **Externalize Secrets**: Use AWS Secrets Manager, HashiCorp Vault, or Kubernetes Secrets
2. ✅ **Rotate JWT Secrets**: Implement periodic secret rotation
3. ✅ **Enable HTTPS**: Use TLS/SSL for all external communication
4. ✅ **API Gateway**: Add Spring Cloud Gateway or Kong for centralized authentication
5. ✅ **Rate Limiting**: Implement rate limiting to prevent abuse

### Scalability

1. ✅ **Horizontal Scaling**: Scale services independently based on load
2. ✅ **Database Connection Pooling**: Configure HikariCP for optimal performance
3. ✅ **Kafka Partitioning**: Use account ID as partition key for ordering guarantees
4. ✅ **Caching**: Add Redis for frequently accessed data (account balances)

### Observability

1. ✅ **Distributed Tracing**: Add Spring Cloud Sleuth + Zipkin
2. ✅ **Centralized Logging**: Use ELK stack (Elasticsearch, Logstash, Kibana)
3. ✅ **Metrics**: Export metrics to Prometheus + Grafana
4. ✅ **Alerting**: Set up alerts for circuit breaker trips, high error rates

### Data Consistency

1. ✅ **Saga Pattern**: Implement compensating transactions for transfer failures
2. ✅ **Idempotency Keys**: Add idempotency to prevent duplicate transactions
3. ✅ **Event Sourcing**: Consider event sourcing for transaction audit trail

---

## Project Structure

```
src/
├── pom.xml                          # Shared library Maven config
├── main/java/bank/application/mvp/shared/
│   ├── JwtUtils.java                # JWT utilities
│   └── dto/
│       ├── ApiResponse.java         # Generic response wrapper
│       ├── TransactionEvent.java    # Kafka event DTO
│       └── AccountBalanceUpdateRequest.java
├── user-auth-service/
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/main/
│       ├── java/bank/application/mvp/userauth/
│       └── resources/
│           ├── application.yml
│           └── db/migration/
├── account-service/
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/main/
│       ├── java/bank/application/mvp/account/
│       └── resources/
│           ├── application.yml
│           └── db/migration/
├── transaction-service/
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/main/
│       ├── java/bank/application/mvp/transaction/
│       └── resources/
│           ├── application.yml
│           └── db/migration/
├── notification-service/
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/main/
│       ├── java/bank/application/mvp/notification/
│       └── resources/
│           ├── application.yml
│           └── db/migration/
├── docker-compose.yml
├── .env.template
├── services-manifest.json
└── README.md
```

---

## Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

---

## License

This project is licensed under the MIT License.

---

## Support

For issues and questions:
- Create an issue in the GitHub repository
- Contact the development team

---

## Acknowledgments

- Spring Boot team for excellent framework
- Resilience4j for circuit breaker implementation
- Apache Kafka for event streaming
- PostgreSQL for robust database support

---

**Status**: ✅ Production-Ready | 4 Services | Event-Driven | Resilient Architecture
