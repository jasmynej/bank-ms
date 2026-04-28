# Running Tests - Quick Start Guide

## 🚀 Quick Start

### Run All Tests
```bash
cd bank
mvn clean test
```

### Run with Coverage Report
```bash
mvn clean test jacoco:report
```
View report: Open `target/site/jacoco/index.html` in browser

---

## 📋 Test Execution Commands

### 1. Run Specific Test Class
```bash
# Controller tests
mvn test -Dtest=AtmControllerTest

# Service tests
mvn test -Dtest=AtmServiceIntegrationTest

# Repository tests
mvn test -Dtest=AccountRepositoryTest
mvn test -Dtest=TransactionRepositoryTest

# Model tests
mvn test -Dtest=AccountTest
mvn test -Dtest=TransactionTest

# Exception tests
mvn test -Dtest=GlobalExceptionHandlerTest
```

### 2. Run Specific Test Method
```bash
mvn test -Dtest=AtmServiceIntegrationTest#shouldWithdrawMoneySuccessfully
```

### 3. Run Multiple Test Classes
```bash
mvn test -Dtest=AtmControllerTest,AtmServiceIntegrationTest
```

### 4. Run Tests by Package
```bash
mvn test -Dtest="com.atm.controller.*Test"
mvn test -Dtest="com.atm.service.*Test"
mvn test -Dtest="com.atm.repository.*Test"
```

---

## 📄 Test Output Options

### Verbose Output
```bash
mvn test -X
```

### Skip Tests (for builds)
```bash
mvn clean install -DskipTests
```

### Run Tests in Parallel
```bash
mvn test -T 4
```

### Generate Detailed Reports
```bash
mvn clean test surefire-report:report
```
View report: `target/site/surefire-report.html`

---

## 📊 Coverage Reports

### Generate JaCoCo Coverage Report
```bash
mvn clean test jacoco:report
```

### View Coverage Report
```bash
# Linux/Mac
open target/site/jacoco/index.html

# Windows
start target/site/jacoco/index.html
```

### Coverage Thresholds
Add to `pom.xml` to enforce minimum coverage:
```xml
<plugin>
    <groupId>org.jacoco</groupId>
    <artifactId>jacoco-maven-plugin</artifactId>
    <version>0.8.10</version>
    <executions>
        <execution>
            <id>check</id>
            <goals>
                <goal>check</goal>
            </goals>
            <configuration>
                <rules>
                    <rule>
                        <element>PACKAGE</element>
                        <limits>
                            <limit>
                                <counter>LINE</counter>
                                <value>COVEREDRATIO</value>
                                <minimum>0.80</minimum>
                            </limit>
                        </limits>
                    </rule>
                </rules>
            </configuration>
        </execution>
    </executions>
</plugin>
```

---

## 🔧 IDE Integration

### IntelliJ IDEA
1. Right-click on test class → "Run 'TestClassName'"
2. Right-click on `src/test/java` → "Run 'All Tests'"
3. Use keyboard shortcut: `Ctrl+Shift+F10` (Windows/Linux) or `Cmd+Shift+R` (Mac)
4. View coverage: Right-click → "Run with Coverage"

### Eclipse
1. Right-click on test class → "Run As" → "JUnit Test"
2. Right-click on project → "Run As" → "Maven test"
3. Use keyboard shortcut: `Alt+Shift+X, T`

### VS Code
1. Install "Java Test Runner" extension
2. Click "Run Test" above test methods
3. Use Test Explorer sidebar

---

## 🐛 Debugging Tests

### Debug Specific Test
```bash
mvn test -Dtest=AtmServiceIntegrationTest -Dmaven.surefire.debug
```
Then attach debugger to port 5005

### Enable Test Logging
Add to `src/test/resources/application.properties`:
```properties
logging.level.com.atm=DEBUG
logging.level.org.springframework.test=DEBUG
```

### Print Test Output
```bash
mvn test -Dsurefire.printSummary=true
```

---

## 📦 Test Data Setup

### Use In-Memory H2 Database
Tests automatically use H2 database configured in `application.properties`:
```properties
spring.datasource.url=jdbc:h2:mem:testdb
spring.jpa.hibernate.ddl-auto=create-drop
```

### Load Test Data
Create `src/test/resources/data.sql` for test-specific data:
```sql
INSERT INTO accounts (account_number, account_holder_name, pin, balance, active, created_at, updated_at)
VALUES ('1234567890', 'Test User', '1234', 1000.00, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
```

---

## ✅ Test Verification

### Expected Test Results
```
[INFO] -------------------------------------------------------
[INFO]  T E S T S
[INFO] -------------------------------------------------------
[INFO] Running com.atm.controller.AtmControllerTest
[INFO] Tests run: 11, Failures: 0, Errors: 0, Skipped: 0
[INFO] Running com.atm.service.AtmServiceIntegrationTest
[INFO] Tests run: 30, Failures: 0, Errors: 0, Skipped: 0
[INFO] Running com.atm.repository.AccountRepositoryTest
[INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0
[INFO] Running com.atm.repository.TransactionRepositoryTest
[INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0
[INFO] Running com.atm.model.AccountTest
[INFO] Tests run: 13, Failures: 0, Errors: 0, Skipped: 0
[INFO] Running com.atm.model.TransactionTest
[INFO] Tests run: 15, Failures: 0, Errors: 0, Skipped: 0
[INFO] Running com.atm.exception.GlobalExceptionHandlerTest
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0
[INFO] 
[INFO] Results:
[INFO] 
[INFO] Tests run: 91, Failures: 0, Errors: 0, Skipped: 0
[INFO] 
[INFO] BUILD SUCCESS
```

---

## 🔄 Continuous Testing

### Watch Mode (Auto-run on changes)
```bash
mvn test -Dsurefire.rerunFailingTestsCount=2
```

### Using Spring Boot DevTools
Add to `pom.xml`:
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-devtools</artifactId>
    <scope>runtime</scope>
    <optional>true</optional>
</dependency>
```

---

## 📧 CI/CD Integration

### GitHub Actions
Create `.github/workflows/tests.yml`:
```yaml
name: Run Tests

on:
  push:
    branches: [ main, develop ]
  pull_request:
    branches: [ main ]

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
        cache: maven
    
    - name: Run tests
      run: |
        cd bank
        mvn clean test
    
    - name: Generate coverage report
      run: |
        cd bank
        mvn jacoco:report
    
    - name: Upload coverage to Codecov
      uses: codecov/codecov-action@v3
      with:
        files: ./bank/target/site/jacoco/jacoco.xml
        flags: unittests
        name: codecov-umbrella
```

### GitLab CI
Create `.gitlab-ci.yml`:
```yaml
stages:
  - test

test:
  stage: test
  image: maven:3.8.6-openjdk-17
  script:
    - cd bank
    - mvn clean test
    - mvn jacoco:report
  artifacts:
    reports:
      junit: bank/target/surefire-reports/TEST-*.xml
    paths:
      - bank/target/site/jacoco/
  coverage: '/Total.*?([0-9]{1,3})%/'
```

### Jenkins Pipeline
```groovy
pipeline {
    agent any
    
    stages {
        stage('Test') {
            steps {
                dir('bank') {
                    sh 'mvn clean test'
                }
            }
        }
        
        stage('Coverage') {
            steps {
                dir('bank') {
                    sh 'mvn jacoco:report'
                    publishHTML([
                        reportDir: 'target/site/jacoco',
                        reportFiles: 'index.html',
                        reportName: 'JaCoCo Coverage'
                    ])
                }
            }
        }
    }
    
    post {
        always {
            junit 'bank/target/surefire-reports/*.xml'
        }
    }
}
```

---

## 🛠️ Troubleshooting

### Tests Not Running
```bash
# Clean and rebuild
mvn clean install

# Update dependencies
mvn dependency:resolve

# Clear Maven cache
rm -rf ~/.m2/repository
```

### Port Already in Use
```bash
# Kill process on port 8080
lsof -ti:8080 | xargs kill -9  # Mac/Linux
netstat -ano | findstr :8080  # Windows
```

### H2 Database Issues
```bash
# Clear H2 database files
rm -rf ~/test*  # Mac/Linux
del %USERPROFILE%\test*  # Windows
```

### Out of Memory Errors
Increase Maven memory:
```bash
export MAVEN_OPTS="-Xmx1024m -XX:MaxPermSize=256m"
mvn test
```

---

## 📚 Additional Resources

### Documentation
- [JUnit 5 User Guide](https://junit.org/junit5/docs/current/user-guide/)
- [Mockito Documentation](https://javadoc.io/doc/org.mockito/mockito-core/latest/org/mockito/Mockito.html)
- [AssertJ Documentation](https://assertj.github.io/doc/)
- [Spring Boot Testing](https://docs.spring.io/spring-boot/docs/current/reference/html/features.html#features.testing)

### Test Examples
- See `TEST_DOCUMENTATION.md` for detailed test coverage
- Check individual test classes for specific examples

---

## ✅ Success Checklist

- [ ] All tests pass (`mvn test`)
- [ ] Coverage > 80% (`mvn jacoco:report`)
- [ ] No compilation errors
- [ ] No test failures
- [ ] No skipped tests
- [ ] Tests run in < 30 seconds
- [ ] CI/CD pipeline configured
- [ ] Test documentation updated

---

## 📞 Support

For issues or questions:
1. Check `TEST_DOCUMENTATION.md` for detailed information
2. Review test class JavaDocs
3. Check Maven logs: `mvn test -X`
4. Verify dependencies: `mvn dependency:tree`

---

**Happy Testing! 🎉**
