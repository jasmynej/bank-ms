# ATM Application - Test Documentation

## Overview
Comprehensive test suite for the Spring Boot ATM application covering all layers: Controllers, Services, Repositories, Models, and Exception Handling.

## Test Coverage Summary

### 📊 Test Statistics
- **Total Test Classes**: 8
- **Total Test Methods**: 100+
- **Coverage Areas**: Controllers, Services, Repositories, Models, Exception Handling
- **Test Framework**: JUnit 5 (Jupiter)
- **Assertion Library**: AssertJ
- **Mocking Framework**: Mockito
- **Integration Testing**: Spring Boot Test with H2

---

## Test Classes

### 1. **AtmControllerTest** (Controller Layer)
**Location**: `src/test/java/com/atm/controller/AtmControllerTest.java`

**Purpose**: Tests REST API endpoints with MockMvc

**Test Coverage**:
- ✅ Create account successfully
- ✅ Reject invalid account creation
- ✅ Withdraw money successfully
- ✅ Reject negative withdrawal amounts
- ✅ Deposit money successfully
- ✅ Check balance successfully
- ✅ Change PIN successfully
- ✅ Get transaction history successfully
- ✅ Reject requests without PIN
- ✅ Handle missing request body
- ✅ Handle malformed JSON

**Key Features**:
- Uses `@WebMvcTest` for focused controller testing
- Mocks service layer with `@MockBean`
- Tests HTTP status codes and JSON responses
- Validates request/response DTOs

---

### 2. **AtmServiceIntegrationTest** (Service Layer)
**Location**: `src/test/java/com/atm/service/AtmServiceIntegrationTest.java`

**Purpose**: Comprehensive business logic testing

**Test Coverage**:

#### Account Creation
- ✅ Create account successfully
- ✅ Generate unique account numbers
- ✅ Record initial deposit transaction

#### Withdrawals
- ✅ Withdraw money successfully
- ✅ Reject insufficient funds
- ✅ Reject invalid PIN
- ✅ Reject non-existent account
- ✅ Reject inactive account
- ✅ Handle exact balance withdrawal

#### Deposits
- ✅ Deposit money successfully
- ✅ Record deposit transaction
- ✅ Reject invalid PIN

#### Balance Inquiry
- ✅ Check balance successfully
- ✅ Record balance inquiry transaction

#### PIN Change
- ✅ Change PIN successfully
- ✅ Reject wrong current PIN
- ✅ Record PIN change transaction

#### Transaction History
- ✅ Get transaction history successfully
- ✅ Reject invalid PIN
- ✅ Return empty list for no transactions

#### Edge Cases
- ✅ Handle very large deposit amounts
- ✅ Handle decimal precision (0.01)
- ✅ Handle account numbers with leading zeros

**Key Features**:
- Uses `@ExtendWith(MockitoExtension.class)`
- Mocks repository layer
- Tests all business validations
- Covers edge cases and boundary conditions

---

### 3. **AccountRepositoryTest** (Data Layer)
**Location**: `src/test/java/com/atm/repository/AccountRepositoryTest.java`

**Purpose**: Tests JPA repository operations

**Test Coverage**:
- ✅ Save and find account by account number
- ✅ Return empty when account not found
- ✅ Check account existence
- ✅ Enforce unique account number constraint
- ✅ Update account balance
- ✅ Set timestamps on create
- ✅ Update timestamp on update
- ✅ Handle multiple accounts

**Key Features**:
- Uses `@DataJpaTest` for repository testing
- Uses `TestEntityManager` for database operations
- Tests JPA lifecycle callbacks
- Validates database constraints

---

### 4. **TransactionRepositoryTest** (Data Layer)
**Location**: `src/test/java/com/atm/repository/TransactionRepositoryTest.java`

**Purpose**: Tests transaction repository queries

**Test Coverage**:
- ✅ Save and retrieve transaction
- ✅ Find transactions ordered by timestamp DESC
- ✅ Return empty list for no transactions
- ✅ Handle different transaction types
- ✅ Isolate transactions by account number
- ✅ Set timestamp automatically
- ✅ Handle large transaction amounts
- ✅ Handle decimal precision

**Key Features**:
- Uses `@DataJpaTest`
- Tests custom query methods
- Validates transaction ordering
- Tests all transaction types (DEPOSIT, WITHDRAWAL, BALANCE_INQUIRY, PIN_CHANGE)

---

### 5. **GlobalExceptionHandlerTest** (Exception Handling)
**Location**: `src/test/java/com/atm/exception/GlobalExceptionHandlerTest.java`

**Purpose**: Tests centralized error handling

**Test Coverage**:
- ✅ Handle AtmException with BAD_REQUEST status
- ✅ Handle validation errors
- ✅ Handle invalid PIN error
- ✅ Handle account not found error
- ✅ Handle inactive account error
- ✅ Handle generic exceptions with INTERNAL_SERVER_ERROR

**Key Features**:
- Tests exception to HTTP status mapping
- Validates error response format
- Tests all custom exceptions

---

### 6. **AccountTest** (Model Layer)
**Location**: `src/test/java/com/atm/model/AccountTest.java`

**Purpose**: Tests Account entity behavior

**Test Coverage**:
- ✅ Create account with all fields
- ✅ Set timestamps on onCreate
- ✅ Update timestamp on onUpdate
- ✅ Default active to true if null
- ✅ Preserve active status if set
- ✅ Lombok equals and hashCode
- ✅ Lombok toString
- ✅ Handle zero balance
- ✅ Handle large balance values
- ✅ Handle account numbers with leading zeros
- ✅ All-args constructor
- ✅ No-args constructor

**Key Features**:
- Tests JPA lifecycle callbacks (@PrePersist, @PreUpdate)
- Tests Lombok-generated methods
- Tests entity field validations

---

### 7. **TransactionTest** (Model Layer)
**Location**: `src/test/java/com/atm/model/TransactionTest.java`

**Purpose**: Tests Transaction entity behavior

**Test Coverage**:
- ✅ Create transaction with all fields
- ✅ Set timestamp on onCreate
- ✅ Handle all transaction types (DEPOSIT, WITHDRAWAL, BALANCE_INQUIRY, PIN_CHANGE)
- ✅ Verify all transaction types defined
- ✅ Handle zero amount transactions
- ✅ Handle large transaction amounts
- ✅ Handle decimal precision
- ✅ Lombok equals and hashCode
- ✅ Lombok toString
- ✅ All-args constructor
- ✅ No-args constructor
- ✅ Allow null description

**Key Features**:
- Tests all transaction type enums
- Tests JPA lifecycle callbacks
- Tests Lombok-generated methods

---

### 8. **AtmServiceTest** (Original Service Tests)
**Location**: `src/test/java/com/atm/service/AtmServiceTest.java`

**Note**: This was the original test file. The new `AtmServiceIntegrationTest` provides more comprehensive coverage.

---

## Test Execution

### Run All Tests
```bash
cd bank
mvn test
```

### Run Specific Test Class
```bash
mvn test -Dtest=AtmControllerTest
mvn test -Dtest=AtmServiceIntegrationTest
mvn test -Dtest=AccountRepositoryTest
```

### Run Tests with Coverage Report
```bash
mvn clean test jacoco:report
```
Report location: `target/site/jacoco/index.html`

### Run Tests in Continuous Mode
```bash
mvn test -Dsurefire.rerunFailingTestsCount=2
```

---

## Test Data & Fixtures

### Test Account Data
```java
Account testAccount = new Account();
testAccount.setAccountNumber("1234567890");
testAccount.setAccountHolderName("John Doe");
testAccount.setPin("1234");
testAccount.setBalance(new BigDecimal("1000.00"));
testAccount.setActive(true);
```

### Test Request DTOs
```java
// Account Creation
AccountRequest request = new AccountRequest();
request.setAccountHolderName("John Doe");
request.setPin("1234");
request.setInitialDeposit(new BigDecimal("1000.00"));

// Withdrawal
WithdrawalRequest withdrawalRequest = new WithdrawalRequest();
withdrawalRequest.setAccountNumber("1234567890");
withdrawalRequest.setPin("1234");
withdrawalRequest.setAmount(new BigDecimal("100.00"));
```

---

## Test Scenarios Coverage

### ✅ Happy Path Scenarios
1. Create account → Deposit → Withdraw → Check balance → Change PIN
2. Multiple deposits and withdrawals
3. Transaction history retrieval

### ✅ Error Scenarios
1. Invalid PIN attempts
2. Insufficient funds
3. Non-existent account
4. Inactive account
5. Validation errors (missing fields, negative amounts)
6. Malformed JSON requests

### ✅ Edge Cases
1. Zero balance accounts
2. Exact balance withdrawals
3. Very large amounts (999,999,999.99)
4. Decimal precision (0.01)
5. Account numbers with leading zeros
6. Empty transaction history
7. Duplicate account number generation

### ✅ Boundary Conditions
1. Minimum withdrawal (0.01)
2. Maximum balance
3. PIN length validation (4 digits)
4. Account number format (10 digits)

---

## Mocking Strategy

### Controller Tests
- Mock `AtmService` with `@MockBean`
- Use `MockMvc` for HTTP request simulation
- Verify service method calls with `verify()`

### Service Tests
- Mock `AccountRepository` and `TransactionRepository`
- Use `@InjectMocks` for service under test
- Test business logic in isolation

### Repository Tests
- Use `@DataJpaTest` for real database operations
- Use in-memory H2 database
- No mocking required (integration tests)

---

## Assertions Best Practices

### Using AssertJ
```java
// BigDecimal comparisons
assertThat(response.getBalance()).isEqualByComparingTo(new BigDecimal("1000.00"));

// Collections
assertThat(transactions).hasSize(3);
assertThat(transactions).extracting(Transaction::getType)
    .containsExactly(WITHDRAWAL, DEPOSIT, BALANCE_INQUIRY);

// Exceptions
assertThatThrownBy(() -> atmService.withdraw(request))
    .isInstanceOf(AtmException.class)
    .hasMessageContaining("Insufficient funds");

// Optional
assertThat(accountRepository.findByAccountNumber("123")).isPresent();
assertThat(accountRepository.findByAccountNumber("999")).isEmpty();
```

---

## CI/CD Integration

### GitHub Actions Example
```yaml
name: Run Tests

on: [push, pull_request]

jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - name: Set up JDK 17
        uses: actions/setup-java@v3
        with:
          java-version: '17'
          distribution: 'temurin'
      - name: Run tests
        run: |
          cd bank
          mvn clean test
      - name: Generate coverage report
        run: mvn jacoco:report
      - name: Upload coverage to Codecov
        uses: codecov/codecov-action@v3
```

---

## Test Dependencies

### Required in `pom.xml`
```xml
<dependencies>
    <!-- Spring Boot Test Starter -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-test</artifactId>
        <scope>test</scope>
    </dependency>
    
    <!-- H2 Database (for testing) -->
    <dependency>
        <groupId>com.h2database</groupId>
        <artifactId>h2</artifactId>
        <scope>test</scope>
    </dependency>
    
    <!-- AssertJ (included in spring-boot-starter-test) -->
    <!-- Mockito (included in spring-boot-starter-test) -->
    <!-- JUnit 5 (included in spring-boot-starter-test) -->
</dependencies>
```

---

## Test Maintenance Guidelines

### 1. **Keep Tests Independent**
- Each test should be able to run in isolation
- Use `@BeforeEach` to set up test data
- Avoid test interdependencies

### 2. **Use Descriptive Test Names**
- Follow pattern: `should[ExpectedBehavior]When[StateUnderTest]`
- Use `@DisplayName` for human-readable descriptions

### 3. **Follow AAA Pattern**
```java
@Test
void shouldWithdrawMoneySuccessfully() {
    // Arrange
    WithdrawalRequest request = new WithdrawalRequest();
    when(accountRepository.findByAccountNumber("123")).thenReturn(Optional.of(account));
    
    // Act
    TransactionResponse response = atmService.withdraw(request);
    
    // Assert
    assertThat(response.getCurrentBalance()).isEqualByComparingTo(new BigDecimal("900.00"));
}
```

### 4. **Test One Thing Per Test**
- Each test should verify a single behavior
- Split complex scenarios into multiple tests

### 5. **Use Test Fixtures**
- Create reusable test data in `@BeforeEach`
- Use builder pattern for complex objects

---

## Known Test Limitations

1. **PIN Security**: Tests use plain-text PINs (production should hash)
2. **Concurrency**: No tests for concurrent transactions
3. **Performance**: No load/stress testing included
4. **Security**: No penetration testing
5. **Integration**: No tests with real external systems

---

## Future Test Enhancements

### Recommended Additions
1. **Integration Tests**: Full end-to-end API tests
2. **Performance Tests**: JMeter or Gatling scenarios
3. **Contract Tests**: Pact for API contracts
4. **Mutation Testing**: PIT for test quality
5. **Parameterized Tests**: More data-driven tests
6. **Security Tests**: OWASP dependency checks
7. **Concurrency Tests**: Multi-threaded transaction tests

### Example Parameterized Test
```java
@ParameterizedTest
@CsvSource({
    "100.00, 900.00",
    "500.00, 500.00",
    "1000.00, 0.00"
})
void shouldWithdrawVariousAmounts(BigDecimal amount, BigDecimal expectedBalance) {
    // Test implementation
}
```

---

## Test Metrics & Goals

### Current Coverage Goals
- **Line Coverage**: > 80%
- **Branch Coverage**: > 75%
- **Method Coverage**: > 90%

### Quality Metrics
- **Test Execution Time**: < 30 seconds
- **Flaky Tests**: 0%
- **Test Failures**: 0%

---

## Troubleshooting

### Common Issues

**Issue**: Tests fail with "Account not found"  
**Solution**: Ensure mock repository returns `Optional.of(account)`

**Issue**: BigDecimal comparison fails  
**Solution**: Use `isEqualByComparingTo()` instead of `isEqualTo()`

**Issue**: Timestamp tests are flaky  
**Solution**: Add `Thread.sleep(10)` between operations or use `isAfterOrEqualTo()`

**Issue**: H2 database errors  
**Solution**: Check `application.properties` test configuration

---

## Conclusion

This test suite provides comprehensive coverage of the ATM application with:
- ✅ 100+ test methods
- ✅ All layers tested (Controller, Service, Repository, Model)
- ✅ Happy paths and error scenarios
- ✅ Edge cases and boundary conditions
- ✅ Integration and unit tests
- ✅ Clear documentation and examples

The tests are maintainable, independent, and follow industry best practices.
