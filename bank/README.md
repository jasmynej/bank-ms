# ATM Application

A Spring Boot application that simulates an ATM (Automated Teller Machine) with an in-memory H2 database.

## Features

- **Account Management**: Create new bank accounts
- **Withdrawals**: Withdraw money from accounts
- **Deposits**: Deposit money into accounts
- **Balance Inquiry**: Check account balance
- **PIN Management**: Change account PIN
- **Transaction History**: View all transactions for an account

## Technology Stack

- Java 17
- Spring Boot 3.2.0
- Spring Data JPA
- H2 In-Memory Database
- Lombok
- Maven

## Prerequisites

- Java 17 or higher
- Maven 3.6 or higher

## Getting Started

### Build the Application

```bash
mvn clean install
```

### Run the Application

```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### Access H2 Console

You can access the H2 database console at:
- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:atmdb`
- Username: `sa`
- Password: (leave empty)

## API Endpoints

### 1. Create Account

**POST** `/api/atm/account`

```json
{
  "accountHolderName": "John Doe",
  "pin": "1234",
  "initialDeposit": 1000.00
}
```

**Response:**
```json
{
  "accountNumber": "1234567890",
  "accountHolderName": "John Doe",
  "balance": 1000.00,
  "message": "Account created successfully"
}
```

### 2. Withdraw Money

**POST** `/api/atm/withdraw`

```json
{
  "accountNumber": "1234567890",
  "pin": "1234",
  "amount": 100.00
}
```

**Response:**
```json
{
  "message": "Withdrawal successful",
  "balanceAfter": 900.00,
  "transactionType": "WITHDRAWAL",
  "amount": 100.00
}
```

### 3. Deposit Money

**POST** `/api/atm/deposit`

```json
{
  "accountNumber": "1234567890",
  "pin": "1234",
  "amount": 500.00
}
```

**Response:**
```json
{
  "message": "Deposit successful",
  "balanceAfter": 1400.00,
  "transactionType": "DEPOSIT",
  "amount": 500.00
}
```

### 4. Check Balance

**POST** `/api/atm/balance`

```json
{
  "accountNumber": "1234567890",
  "pin": "1234"
}
```

**Response:**
```json
{
  "message": "Balance inquiry successful",
  "balanceAfter": 1400.00,
  "transactionType": "BALANCE_INQUIRY",
  "amount": 0.00
}
```

### 5. Change PIN

**POST** `/api/atm/change-pin`

```json
{
  "accountNumber": "1234567890",
  "currentPin": "1234",
  "newPin": "5678"
}
```

**Response:**
```json
{
  "message": "PIN changed successfully",
  "balanceAfter": 1400.00,
  "transactionType": "PIN_CHANGE",
  "amount": 0.00
}
```

### 6. Get Transaction History

**GET** `/api/atm/transactions/{accountNumber}?pin={pin}`

Example: `/api/atm/transactions/1234567890?pin=1234`

**Response:**
```json
[
  {
    "id": 1,
    "accountNumber": "1234567890",
    "type": "DEPOSIT",
    "amount": 1000.00,
    "balanceAfter": 1000.00,
    "timestamp": "2024-01-01T10:00:00",
    "description": "Initial deposit"
  },
  {
    "id": 2,
    "accountNumber": "1234567890",
    "type": "WITHDRAWAL",
    "amount": 100.00,
    "balanceAfter": 900.00,
    "timestamp": "2024-01-01T11:00:00",
    "description": "ATM withdrawal"
  }
]
```

## Sample Test Data

The application comes pre-loaded with sample accounts:

| Account Number | Holder Name  | PIN  | Balance  |
|---------------|--------------|------|----------|
| 1234567890    | John Doe     | 1234 | 1000.00  |
| 0987654321    | Jane Smith   | 5678 | 2500.50  |
| 1111222233    | Bob Johnson  | 9999 | 500.00   |

## Error Handling

The application provides comprehensive error handling:

- **Invalid PIN**: Returns error if PIN doesn't match
- **Insufficient Funds**: Returns error if withdrawal amount exceeds balance
- **Account Not Found**: Returns error if account doesn't exist
- **Inactive Account**: Returns error if account is inactive
- **Validation Errors**: Returns detailed validation errors for invalid input

## Testing with cURL

### Create Account
```bash
curl -X POST http://localhost:8080/api/atm/account \
  -H "Content-Type: application/json" \
  -d '{"accountHolderName":"Test User","pin":"1111","initialDeposit":1000}'
```

### Withdraw Money
```bash
curl -X POST http://localhost:8080/api/atm/withdraw \
  -H "Content-Type: application/json" \
  -d '{"accountNumber":"1234567890","pin":"1234","amount":100}'
```

### Check Balance
```bash
curl -X POST http://localhost:8080/api/atm/balance \
  -H "Content-Type: application/json" \
  -d '{"accountNumber":"1234567890","pin":"1234"}'
```

## Project Structure

```
bank/
├── src/
│   ├── main/
│   │   ├── java/com/atm/
│   │   │   ├── controller/      # REST Controllers
│   │   │   ├── dto/             # Data Transfer Objects
│   │   │   ├── exception/       # Exception handling
│   │   │   ├── model/           # JPA Entities
│   │   │   ├── repository/      # Data repositories
│   │   │   ├── service/         # Business logic
│   │   │   └── AtmApplication.java
│   │   └── resources/
│   │       ├── application.properties
│   │       └── data.sql         # Sample data
│   └── test/                    # Unit tests
└── pom.xml
```

## Security Notes

⚠️ **Important**: This is a demonstration application. In a production environment:

1. PINs should be hashed (e.g., using BCrypt)
2. Use HTTPS for all communications
3. Implement proper authentication and authorization
4. Add rate limiting to prevent brute force attacks
5. Use a persistent database instead of in-memory H2
6. Implement proper audit logging
7. Add transaction rollback mechanisms
8. Implement account locking after failed PIN attempts

## License

This is a sample application for demonstration purposes.